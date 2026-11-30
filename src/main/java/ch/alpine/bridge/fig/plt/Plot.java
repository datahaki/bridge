// code by legion
package ch.alpine.bridge.fig.plt;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.col.Colors;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.grd.AxisConfig;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Plot.html">Plot</a> */
public class Plot extends UnaryShowable {
  static final int PROBE_RESOLUTION = 40;
  private static final int FILL_ALPHA = 64;

  /** @param suo
   * @param domain
   * @return */
  public static Showable of(ScalarUnaryOperator suo, Clip domain, PlotOption... options) {
    return new Plot(suo, domain, options);
  }

  // ---
  private final Path2D.Double path = new Path2D.Double();

  /** @param suo
   * @param domain may be null, in which case the plot is empty
   * @param whether area between function and axis is shaded */
  private Plot(ScalarUnaryOperator suo, Clip domain, PlotOption... options) {
    super(suo, domain, options);
  }

  @Override // from Showable
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    Optional<Clip> optional = x_clip(showableConfig);
    if (optional.isPresent()) {
      Clip x_clip = optional.orElseThrow();
      if (x_clip.isNonDegenerate())
        render(showableConfig, graphics, x_clip);
    }
  }

  private void render(ShowableConfig showableConfig, Graphics2D graphics, Clip x_clip) {
    graphics.setColor(getColor());
    graphics.setStroke(getStroke());
    final int x0 = (int) Math.round(showableConfig.axisConfigX().model2pixel(x_clip.min()));
    final int x1 = (int) Math.round(showableConfig.axisConfigX().model2pixel(x_clip.max()));
    // TODO values NaN, Inf are just skipped right now, see BrokenSUO
    AxisConfig axisConfigY = showableConfig.axisConfigY();
    Tensor domain = Subdivide.increasing(x_clip, x1 - x0);
    path.reset();
    path.moveTo(x0, axisConfigY.model2pixel(suo.apply(domain.Get(0))));
    for (int i = 1; i < domain.length(); ++i)
      path.lineTo(x0 + i, axisConfigY.model2pixel(suo.apply(domain.Get(i))));
    graphics.draw(path);
    if (flags.contains(PlotOption.FILL)) {
      path.lineTo(x1, axisConfigY.model2pixel(suo.apply(x_clip.max()).zero()));
      path.lineTo(x0, axisConfigY.model2pixel(suo.apply(x_clip.min()).zero()));
      graphics.setColor(Colors.withAlpha(getColor(), FILL_ALPHA));
      graphics.fill(path);
    }
  }

  @Override // from Showable
  public Optional<CoordinateBoundingBox> fullPlotRange() {
    if (domain.isNonDegenerate()) {
      Clip clip = StaticHelper.minMax(Subdivide.intermediate_increasing(domain, PROBE_RESOLUTION).maps(suo));
      if (Objects.nonNull(clip))
        return Optional.of(CoordinateBoundingBox.of(domain, clip));
    }
    return Optional.empty();
  }
}
