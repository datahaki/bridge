// code by jph
// adapted by gemini
package ch.alpine.bridge.fig.plt;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Optional;

import ch.alpine.bridge.fig.BackgroundPlotMarker;
import ch.alpine.bridge.fig.BarLegend;
import ch.alpine.bridge.fig.BarLegendPlot;
import ch.alpine.bridge.fig.ShowOptions;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.ext.Integers;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/ArrayPlot.html">ArrayPlot</a> */
public class ImagePlot extends BarLegendPlot implements BackgroundPlotMarker {
  public static ImagePlot of( //
      BufferedImage bufferedImage, ImageResize imageResize, CoordinateBoundingBox cbb, BarLegend barLegend, boolean flipY, Scalar aspectRatio) {
    return new ImagePlot(bufferedImage, imageResize, cbb, barLegend, flipY, aspectRatio);
  }

  public static ImagePlot of( //
      BufferedImage bufferedImage, ImageResize imageResize, CoordinateBoundingBox cbb, boolean flipY, Scalar aspectRatio) {
    return of(bufferedImage, imageResize, cbb, null, flipY, aspectRatio);
  }

  public static ImagePlot of(BufferedImage bufferedImage, CoordinateBoundingBox cbb, boolean flipY, Scalar aspectRatio) {
    return of(bufferedImage, ImageResize.DEGREE_1, cbb, flipY, aspectRatio);
  }

  public static ImagePlot of(BufferedImage bufferedImage, CoordinateBoundingBox cbb) {
    return of(bufferedImage, cbb, false, null);
  }

  public static ImagePlot of(BufferedImage bufferedImage, ImageResize imageResize) {
    return of(bufferedImage, imageResize, StaticHelper.shift(bufferedImage), true, RealScalar.ONE);
  }

  public static ImagePlot of(BufferedImage bufferedImage) {
    return of(bufferedImage, ImageResize.DEGREE_1);
  }

  // ---
  private final BufferedImage bufferedImage;
  private final Object interpolationHint;
  private final BarLegend barLegend;
  private final boolean flipY;
  private final Scalar aspectRatio;
  private final Tensor modelPoint = Tensors.vector(0, 0);

  protected ImagePlot( //
      BufferedImage bufferedImage, //
      ImageResize imageResize, //
      CoordinateBoundingBox cbb, //
      BarLegend barLegend, boolean flipY, Scalar aspectRatio) {
    super(cbb);
    Integers.requireEquals(cbb.dimensions(), 2);
    this.bufferedImage = bufferedImage;
    this.interpolationHint = toInterpolationHint(imageResize);
    this.barLegend = barLegend;
    this.flipY = flipY;
    this.aspectRatio = aspectRatio;
  }

  private static Object toInterpolationHint(ImageResize imageResize) {
    return switch (imageResize) {
    case DEGREE_0 -> RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
    case DEGREE_1 -> RenderingHints.VALUE_INTERPOLATION_BILINEAR;
    default -> RenderingHints.VALUE_INTERPOLATION_BICUBIC;
    };
  }

  @Override // from Showable
  public final void render(ShowableConfig showableConfig, Graphics2D graphics) {
    Scalar xMin = cbb.clip(0).min();
    Scalar xMax = cbb.clip(0).max();
    Scalar yMin = flipY ? cbb.clip(1).min() : cbb.clip(1).max();
    Scalar yMax = flipY ? cbb.clip(1).max() : cbb.clip(1).min();
    modelPoint.set(xMin, 0);
    modelPoint.set(yMin, 1);
    Point2D ul = showableConfig.model2point(modelPoint);
    modelPoint.set(xMax, 0);
    modelPoint.set(yMax, 1);
    Point2D dr = showableConfig.model2point(modelPoint);
    // TODO for ArrayShowable the zoom should be limited
    int width = (int) Math.floor(dr.getX() - ul.getX()) + 1;
    int height = (int) Math.floor(dr.getY() - ul.getY()) + 1;
    if (0 < width && 0 < height) {
      Object previousHint = graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
      graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolationHint);
      try {
        graphics.drawImage(bufferedImage, (int) ul.getX(), (int) ul.getY(), width, height, null);
      } finally {
        if (previousHint != null)
          graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, previousHint);
      }
    }
  }

  @Override
  protected final BarLegend barLegend() {
    return barLegend;
  }

  @Override // from Showable
  public final Optional<Scalar> aspectRatioHint() {
    return Optional.ofNullable(aspectRatio);
  }

  @Override
  public void modifyOptions(ShowOptions showOptions) {
    if (flipY)
      showOptions.axisOptionsY.flags.set(AxisOption.INCR, false);
  }
}
