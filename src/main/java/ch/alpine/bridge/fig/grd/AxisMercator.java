// code by jph
package ch.alpine.bridge.fig.grd;

import java.io.Serializable;

import ch.alpine.bridge.fig.tic.Ticks;
import ch.alpine.bridge.fig.tic.TicksDec;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensors;

/** used for geo component mercator projection */
public record AxisMercator(TilePixel origin) implements AxisMap, Serializable {
  @Override
  public Scalar model2range(Scalar model) {
    // TODO computation wasteful since only Y component is needed
    // FIXME model may be out of model_clip ! for instance the dayline
    TilePixel tilePixel = origin.from(Tensors.of(model.zero(), model)).orElseThrow(); //
    return RealScalar.of(tilePixel.absY() - origin.absY());
  }

  @Override
  public Scalar range2model(Scalar range) {
    int pixel = range.number().intValue();
    // TODO computation wasteful since only Y component is needed
    return SI.DEGREES.unitConvert(origin.shift(0, pixel).lon_lat().Get(1));
  }

  @Override
  public TickOption tickOption() {
    return TickOption.MODEL;
  }

  @Override
  public String format(Scalar model) {
    return TickToString.formatValue(model);
  }

  @Override
  public Ticks ticks() {
    return TicksDec.DENSE;
  }
}
