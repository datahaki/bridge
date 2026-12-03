// code by jph
package ch.alpine.bridge.geo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.DeterminateScalarQ;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.qty.DateTime;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.UnitSystem;
import ch.alpine.tensor.sca.Mod;
import ch.alpine.tensor.sca.tri.ArcCos;
import ch.alpine.tensor.sca.tri.ArcTan;
import ch.alpine.tensor.sca.tri.Cos;
import ch.alpine.tensor.sca.tri.Sin;
import ch.alpine.tensor.sca.tri.Tan;

public record Sunpoint(Scalar lon, Scalar lat) implements Serializable {
  private static final Mod MOD_LON = Mod.function(Pi.TWO, Pi.VALUE.negate());
  private static final Mod MOD_LAT = Mod.function(Pi.VALUE, Pi.HALF.negate());
  private static final Scalar RAD_PER_SEC = UnitSystem.SI().apply(Quantity.of(-360, "deg*days^-1"));
  private static final Scalar AXIAL_TILT = SI.DEGREES.equipWithUnitNormalize(23.44);

  public static Sunpoint now() {
    return of(LocalDateTime.now(ZoneOffset.UTC));
  }

  /** @param localDateTime should be in UTC !
   * @return */
  public static Sunpoint of(LocalDateTime localDateTime) {
    LocalDate localDate = localDateTime.toLocalDate();
    LocalTime localTime = localDateTime.toLocalTime();
    Scalar diff = DateTime.of(localDate, localTime).subtract(DateTime.of(localDate, LocalTime.NOON));
    // Day 81 corresponds roughly to March 21, the vernal (spring) equinox.
    int solar = localDateTime.getDayOfYear() - 81;
    // Converts the day offset into an orbital angle (in degrees) representing
    // Earth's position along its yearly orbit around the Sun, accounting for leap years via 365.25.
    Scalar angle = SI.TURNS.equipWithUnitNormalize(solar / 365.25);
    return new Sunpoint( //
        MOD_LON.apply(diff.multiply(RAD_PER_SEC)), //
        AXIAL_TILT.multiply(Sin.FUNCTION.apply(angle)));
  }

  public Scalar fromLongitude(Scalar _lon) {
    Scalar x = Tan.FUNCTION.apply(lat);
    Scalar y = Cos.FUNCTION.apply(_lon.subtract(lon)).negate();
    Scalar result = MOD_LAT.apply(ArcTan.of(x, y));
    Scalar expect = ArcTan.FUNCTION.apply(y.divide(x));
    Tolerance.CHOP.requireClose(result, expect);
    return result;
  }

  Tensor fromLatitude(Scalar phi) {
    Scalar tan_delta = Tan.FUNCTION.apply(lat);
    Scalar dl = ArcCos.FUNCTION.apply(Tan.FUNCTION.apply(phi).multiply(tan_delta).negate());
    boolean good = DeterminateScalarQ.of(dl) && dl instanceof RealScalar;
    if (good) {
      Scalar l1 = lon.add(dl);
      Scalar l2 = lon.subtract(dl);
      return Tensors.of(l1, l2);
    }
    return Tensors.unmodifiableEmpty();
  }

  public Tensor lon_lat() {
    return Tensors.of(lon, lat);
  }
}
