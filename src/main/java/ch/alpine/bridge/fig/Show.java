// code by gjoel, jph
package ch.alpine.bridge.fig;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.geo.TileFit;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.ExactScalarQ;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.col.ColorDataLists;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.CoordinateBounds;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Round;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Show.html">Show</a> */
// TODO zoom does not work indefinitely yet!
public final class Show implements Serializable {
  private final List<Showable> showables = new ArrayList<>();
  public final ShowOptions showOptions = new ShowOptions();
  private final ColorDataIndexed colorDataIndexed;
  private int nonBackgroundIndex = 0;
  // ---
  private CoordinateBoundingBox cbb = null;
  private AspectRatio aspectRatio = AspectRatio.self();

  /** @param colorDataIndexed to assign a default color to a showable when
   * passed via {@link #add(Showable)} */
  public Show(ColorDataIndexed colorDataIndexed) {
    this.colorDataIndexed = Objects.requireNonNull(colorDataIndexed);
  }

  /** uses Mathematica default color scheme */
  public Show() {
    this(ColorDataLists._097.cyclic());
  }

  public Show(String string) {
    this();
    setShowLabel(string);
  }

  /** @param showable
   * @return given showable */
  public Showable add(Showable showable) {
    showable.setColor(showable instanceof BackgroundPlotMarker //
        ? BackgroundPlotMarker.LEGEND_COLOR
        : colorDataIndexed.getColor(nonBackgroundIndex++));
    if (showable instanceof BarLegendPlot barLegendPlot && //
        barLegendPlot.getAspectRatioOneHint())
      setAspectRatioOne();
    showable.modifyOptions(showOptions);
    showables.add(showable);
    return showable;
  }

  /** @param string to appear above plot */
  public void setShowLabel(String string) {
    showOptions.showLabel = Objects.requireNonNull(string);
  }

  /** @return */
  public String getShowLabel() {
    return showOptions.showLabel;
  }

  public void setFont(Font font) {
    showOptions.font = font;
  }

  /** @param cbb null is permitted in which case the function
   * {@link #render(Graphics, Rectangle)} determines the coordinate bounds
   * if the cbb is non-null but has degenerate intervals,
   * these intervals are expanded by +-1 */
  public void setCbbNonDegenerate(CoordinateBoundingBox cbb) {
    this.cbb = Objects.isNull(cbb) //
        ? cbb
        : StaticHelper.nonDegenerate(cbb);
  }

  /** @return may be null */
  // TODO current design is so that value is calculated only after drawing :-(
  public CoordinateBoundingBox getCbb() {
    return cbb;
  }

  public CoordinateBoundingBox deriveCbbNonDegenerate() {
    if (Objects.isNull(getCbb())) {
      // IO.println("HERE "+showables.stream().count());
      showables.stream() //
          .flatMap(showable -> showable.fullPlotRange().stream()) //
          .reduce(CoordinateBounds::cover) //
          .ifPresent(this::setCbbNonDegenerate);
    }
    return getCbb();
  }

  public boolean isEmpty() {
    return showables.isEmpty();
  }

  /** @param xStep exact scalar, for instance 1
   * @param yStep
   * @see ExactScalarQ */
  public void setAspectRatio(Scalar xStep, Scalar yStep) {
    // TODO throw exception if axis X and Y are not compatible unit etc.
    aspectRatio = AspectRatio.user(ExactScalarQ.require(xStep.divide(yStep)));
  }

  /** Remark: our implementation is inconsistent with Mathematica
   * Mathematica::"Automatic" is 1 in the tensor lib */
  public void setAspectRatioOne() {
    setAspectRatio(RealScalar.ONE, RealScalar.ONE);
  }

  public void setAspectRatioMaxFit() {
    aspectRatio = AspectRatio.mfit();
  }

  private Scalar ratio() {
    return switch (aspectRatio.type()) {
    case SELF -> showables.stream() //
        .map(Showable::aspectRatioHint) //
        .flatMap(Optional::stream) //
        .findFirst().orElse(null);
    case USER -> aspectRatio.ratio();
    case MFIT -> null;
    };
  }

  /** @param graphics
   * @param rectangle
   * @return null if input rectangle is unsuitable for drawing */
  // TODO should return value be null or .empty !!?!??!
  public ShowableConfig render(Graphics _g, Rectangle _r) {
    Rectangle rectangle = new Rectangle(_r);
    if (rectangle.width <= 1 || rectangle.height <= 1)
      return null;
    CoordinateBoundingBox cbb = deriveCbbNonDegenerate();
    if (Objects.nonNull(cbb)) {
      Scalar ratio = ratio();
      if (Objects.nonNull(ratio)) {
        Tensor a = Tensor.of(cbb.stream().map(Clip::length), cbb.dimensions());
        a.set(ratio::multiply, 1);
        Tensor b = Tensors.vector(rectangle.width, rectangle.height);
        Optional<Tensor> optional = CbbFit.inside(a, b);
        if (optional.isEmpty())
          return null;
        Tensor c = optional.orElseThrow();
        rectangle.width = Round.intValueExact(c.Get(0));
        rectangle.height = Round.intValueExact(c.Get(1));
        if (rectangle.width <= 1 || rectangle.height <= 1)
          return null;
      }
    }
    if (Objects.nonNull(cbb)) {
      if (showables.stream().anyMatch(TileBackgroundPlot.class::isInstance)) {
        Optional<TileFit> optional = TileFit.fitBoundingBox(rectangle, cbb);
        if (optional.isPresent()) {
          TileFit geoFit = optional.orElseThrow();
          cbb = geoFit.cbb();
          showOptions.axisOptionsY.axisMap = new AxisMercator(geoFit.tilePixel());
        }
      }
      // at the moment a cbb is expanded to non-degenerate in both dimensions
      // if (cbb.clip(0).isNonDegenerate() && cbb.clip(1).isNonDegenerate())
      ShowableConfig showableConfig = showOptions.config(rectangle, cbb);
      showRender(_g, showableConfig);
      return showableConfig;
      // else
      // IO.println("degenerate "+cbb);
    }
    return ShowableConfig.empty(rectangle);
  }

  public void showRender(Graphics _g, ShowableConfig showableConfig) {
    new ShowRender(showables, showOptions, showableConfig).render(_g);
  }

  /** @param graphics
   * @param rectangle
   * @return */
  public ShowableConfig render_autoIndent(Graphics graphics, Rectangle rectangle) {
    graphics.setFont(showOptions.font);
    return render(graphics, defaultInsets(rectangle, graphics.getFontMetrics()));
  }

  /** function allows to draw grid
   * 
   * @param dimension
   * @param fontMetrics
   * @return */
  public static Optional<Rectangle> optionalDefaultInsets(Dimension dimension, FontMetrics fontMetrics) {
    Rectangle rectangle = defaultInsets(new Rectangle(new Point(), dimension), fontMetrics);
    return Optional.ofNullable(1 < rectangle.width && 1 < rectangle.height //
        ? rectangle
        : null);
  }

  /** Careful: the width, or height of the returned rectangle may be negative
   * 
   * @param dimension
   * @param fontSize for instance graphics.getFont().getSize()
   * @return */
  public static Rectangle defaultInsets(Rectangle rectangle, FontMetrics fontMetrics) {
    int fontAd = fontMetrics.getAscent() + fontMetrics.getDescent();
    Insets insets = new Insets( //
        fontAd + 1, // top showLabel + frame width
        70, // left
        1 + ShowOptions.GAP + ShowOptions.TICK + fontAd, // bottom
        10); // right
    return new Rectangle( //
        rectangle.x + insets.left, //
        rectangle.y + insets.top, //
        rectangle.width - insets.left - insets.right, //
        rectangle.height - insets.top - insets.bottom);
  }

  public List<Showable> showables() {
    return Collections.unmodifiableList(showables);
  }
}
