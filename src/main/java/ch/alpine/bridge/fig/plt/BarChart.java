// code by gemini, jph
package ch.alpine.bridge.fig.plt;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import ch.alpine.bridge.fig.BaseShowable;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Sign;

/** <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/BarChart.html">BarChart</a> */
public class BarChart extends BaseShowable {
  private static final double DEFAULT_WIDTH = 0.8;

  /** @param series matrix of shape (numSeries x numCategories)
   * @param plotOptions optional plot options */
  public static Showable of(Tensor series, PlotOption... plotOptions) {
    Set<PlotOption> set = EnumSet.of(PlotOption.FILL);
    Arrays.stream(plotOptions).forEach(set::add);
    return new BarChart(series, DEFAULT_WIDTH, set);
  }

  private record Bar(Scalar xMin, Scalar xMax, Scalar yBottom, Scalar yTop) {
    void appendTo(ShowableConfig config, Path2D path) {
      Point2D bl = config.model2point(Tensor.wrap(xMin, yBottom));
      Point2D br = config.model2point(Tensor.wrap(xMax, yBottom));
      Point2D tr = config.model2point(Tensor.wrap(xMax, yTop));
      Point2D tl = config.model2point(Tensor.wrap(xMin, yTop));
      path.moveTo(bl.getX(), bl.getY());
      path.lineTo(br.getX(), br.getY());
      path.lineTo(tr.getX(), tr.getY());
      path.lineTo(tl.getX(), tl.getY());
      path.closePath();
    }
  }

  private record SeriesBars(int seriesIndex, List<Bar> bars) {
    void render(ShowableConfig config, Graphics2D graphics, Path2D path, Color baseColor, int totalSeries, boolean fill) {
      if (bars.isEmpty())
        return;
      path.reset();
      bars.forEach(bar -> bar.appendTo(config, path));
      Color seriesColor = seriesShade(baseColor, seriesIndex, totalSeries);
      if (fill) {
        graphics.setColor(seriesColor);
        graphics.fill(path);
        graphics.setColor(seriesColor.darker());
        graphics.draw(path);
      } else {
        graphics.setColor(seriesColor);
        graphics.draw(path);
      }
    }

    private static Color seriesShade(Color base, int index, int count) {
      if (count <= 1)
        return base;
      float[] hsb = Color.RGBtoHSB(base.getRed(), base.getGreen(), base.getBlue(), null);
      float hueShift = (float) index / count * 0.35f;
      return Color.getHSBColor((hsb[0] + hueShift) % 1.0f, hsb[1], hsb[2]);
    }
  }

  // ---
  private final List<Integer> dims;
  private final Tensor y_points;
  private final List<SeriesBars> seriesBars;
  private final Set<PlotOption> set;
  private final Path2D.Double path = new Path2D.Double();

  BarChart(Tensor series, double barWidth, Set<PlotOption> set) {
    dims = Dimensions.of(series);
    this.set = set;
    y_points = computeAnchors(series);
    this.seriesBars = buildSeriesBars(series, barWidth);
  }

  private boolean isStacked() {
    return set.contains(PlotOption.STACKED);
  }

  private static final Scalar ofs = Rational.HALF;

  private Tensor computeAnchors(Tensor series) {
    Tensor anchors = Tensors.empty();
    int numSeries = series.length();
    if (numSeries == 0)
      return anchors;
    int numCats = dims.get(1);
    for (int c = 0; c < numCats; ++c) {
      Scalar posAcc = series.Get(0, 0).zero();
      Scalar negAcc = posAcc;
      for (int s = 0; s < numSeries; ++s) {
        Scalar y = series.Get(s, c);
        if (!isStacked())
          anchors.append(y);
        else //
        if (Sign.isPositiveOrZero(y)) {
          posAcc = posAcc.add(y);
          anchors.append(posAcc);
        } else {
          negAcc = negAcc.add(y);
          anchors.append(negAcc);
        }
      }
    }
    return anchors;
  }

  private List<SeriesBars> buildSeriesBars(Tensor series, double barWidth) {
    int numSeries = series.length();
    if (numSeries == 0)
      return List.of();
    int numCats = dims.get(1);
    Scalar zero = series.Get(0, 0).zero();
    List<List<Bar>> perSeries = new ArrayList<>(numSeries);
    for (int s = 0; s < numSeries; ++s)
      perSeries.add(new ArrayList<>(numCats));
    double subWidth = barWidth / numSeries;
    double halfFull = barWidth * 0.5;
    for (int c = 0; c < numCats; ++c) {
      double center = c + ofs.number().doubleValue();
      Scalar posBase = zero;
      Scalar negBase = zero;
      for (int s = 0; s < numSeries; ++s) {
        Scalar y = series.Get(s, c);
        if (!isStacked()) {
          double x0 = center - halfFull + s * subWidth;
          double x1 = x0 + subWidth;
          Scalar yBot = Scalars.lessThan(zero, y) ? zero : y;
          Scalar yTop = Scalars.lessThan(zero, y) ? y : zero;
          perSeries.get(s).add(new Bar(RealScalar.of(x0), RealScalar.of(x1), yBot, yTop));
        } else {
          Scalar x0 = RealScalar.of(center - halfFull);
          Scalar x1 = RealScalar.of(center + halfFull);
          if (!Scalars.lessThan(y, y.zero())) {
            Scalar nextTop = posBase.add(y);
            perSeries.get(s).add(new Bar(x0, x1, posBase, nextTop));
            posBase = nextTop;
          } else {
            Scalar nextBot = negBase.add(y);
            perSeries.get(s).add(new Bar(x0, x1, nextBot, negBase));
            negBase = nextBot;
          }
        }
      }
    }
    List<SeriesBars> result = new ArrayList<>(numSeries);
    for (int s = 0; s < numSeries; ++s) {
      result.add(new SeriesBars(s, perSeries.get(s)));
    }
    return result;
  }

  @Override // from Showable
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    graphics.setStroke(getStroke());
    boolean fill = set.contains(PlotOption.FILL);
    for (SeriesBars sb : seriesBars)
      sb.render(showableConfig, graphics, path, getColor(), dims.get(0), fill);
  }

  @Override
  public Optional<CoordinateBoundingBox> fullPlotRange() {
    if (Tensors.isEmpty(y_points))
      return Optional.empty();
    Clip y_clip = StaticHelper.minMax(y_points);
    y_clip = Clips.cover(y_clip, Clips.absolute(y_clip.min().zero()));
    return Optional.of(CoordinateBoundingBox.of( //
        Clips.positive(dims.get(1)), //
        y_clip));
  }
}
