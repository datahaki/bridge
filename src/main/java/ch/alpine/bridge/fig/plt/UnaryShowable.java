// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Graphics2D;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.fig.BaseShowable;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

/** used by {@link Plot} and {@link ReImPlot} */
public abstract class UnaryShowable extends BaseShowable {
  protected final ScalarUnaryOperator suo;
  protected final Clip domain;

  /** @param suo
   * @param domain may be null, in which case the plot is empty
   * @param whether area between function and axis is shaded */
  protected UnaryShowable(ScalarUnaryOperator suo, Clip domain, PlotOption... plotOptions) {
    this.suo = suo;
    this.domain = Objects.requireNonNull(domain);
    Arrays.stream(plotOptions).forEach(flags::add);
  }

  @Override // from Showable
  public final void render(ShowableConfig showableConfig, Graphics2D graphics) {
    Clip v_clip = showableConfig.axisConfigX().model_clip();
    Optional<Clip> optional = flags.contains(PlotOption.STRICT) //
        ? Clips.optionalIntersection(v_clip, domain).filter(Clip::isNonDegenerate)
        : Optional.ofNullable(v_clip);
    if (optional.isPresent()) {
      Clip x_clip = optional.orElseThrow();
      if (x_clip.isNonDegenerate())
        render(showableConfig, graphics, x_clip);
    }
  }

  protected abstract void render(ShowableConfig showableConfig, Graphics2D graphics, Clip x_clip);
}
