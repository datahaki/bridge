// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.col.Colors;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Floor;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/DiscretePlot.html">DiscretePlot</a> */
public class DiscretePlot extends UnaryShowable {
  /** @param suo
   * @param domain may be null, in which case the plot is empty
   * @return */
  public static Showable of(ScalarUnaryOperator suo, Clip domain, PlotOption... plotOptions) {
    return new DiscretePlot(suo, domain);
  }

  private DiscretePlot(ScalarUnaryOperator suo, Clip domain, PlotOption... plotOptions) {
    super(suo, domain, plotOptions);
  }

  @Override
  protected void render(ShowableConfig showableConfig, Graphics2D graphics, Clip x_clip) {
    // TODO reundant to ListDiscretePlot
    Clip clip = Clips.interval( //
        Ceiling.FUNCTION.apply(x_clip.min()), //
        Floor.FUNCTION.apply(x_clip.max()));
    Tensor samples = Range.closed(clip);
    Color color = Colors.withAlpha(getColor(), 64);
    double radius = 2.5;
    graphics.setStroke(getStroke());
    for (Tensor _x : samples) {
      Scalar x = (Scalar) _x;
      Scalar y = suo.apply(x);
      Point2D point2d = showableConfig.model2point(Tensors.of(x, y));
      double y0 = showableConfig.axisConfigY().model2pixel(y.zero());
      graphics.setColor(color);
      graphics.draw(new Line2D.Double(point2d.getX(), y0, point2d.getX(), point2d.getY()));
      graphics.setColor(getColor());
      graphics.fill(new Ellipse2D.Double(point2d.getX() - radius, point2d.getY() - radius, 2 * radius, 2 * radius));
    }
  }

  @Override // from Showable
  public Optional<CoordinateBoundingBox> fullPlotRange() {
    if (Objects.nonNull(domain) && domain.isNonDegenerate()) {
      Tensor samples = Range.of( //
          Scalars.bigIntegerValueExact(domain.min()), //
          Scalars.bigIntegerValueExact(domain.max()));
      Clip clip = StaticHelper.minMax(samples.maps(suo));
      if (Objects.nonNull(clip))
        return Optional.of(CoordinateBoundingBox.of(domain, clip));
    }
    return Optional.empty();
  }
}
