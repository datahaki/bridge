// code by jph
package ch.alpine.bridge.fig.grd;

import java.io.Serializable;

import ch.alpine.bridge.fig.tic.Ticks;
import ch.alpine.bridge.fig.tic.TicksDec;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.qty.UnitSystem;

/** used for geo component mercator projection */
public record AxisMercator(TilePixel origin) implements AxisMap, Serializable {
  @Override
  public Scalar model2range(Scalar model) {
    model = UnitSystem.SI().apply(model);
    model = TilePixel.LAT_DOMAIN.apply(model);
    TilePixel tilePixel = origin.from(model.zero(), model).orElseThrow(); //
    return RealScalar.of(tilePixel.absY() - origin.absY());
  }

  @Override
  public Scalar range2model(Scalar range) {
    // TODO possibly check that range is integer
    int pixel = range.number().intValue();
    return SI.DEGREES.unitConvert(origin.shiftClip(0, pixel).lat_center());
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
