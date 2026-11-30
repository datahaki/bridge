// code by jph
package ch.alpine.bridge.fig.tic;

import java.io.Serializable;
import java.util.stream.Stream;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.QuantityUnit;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Sign;
import ch.alpine.tensor.sca.exp.Log10;
import ch.alpine.tensor.sca.pow.Power;

public abstract class AbstractTicks implements Ticks, Serializable {
  @Override
  public final Stream<Scalar> stream(Clip clip, Scalar factor) {
    // IO.println(clip);
    Scalar step = enhancedStep(clip.length().multiply(factor));
    return Stream.iterate( //
        Ceiling.toMultipleOf(step).apply(clip.min()), //
        Scalars.lessEquals(clip.max()), //
        step::add);
  }

  /** @param lowerBound positive
   * @return value equal or greater than lowerBound */
  abstract Scalar enhancedStep(Scalar lowerBound);

  protected static Scalar bumpPreserveUnit(Scalar lowerBound) {
    Sign.requirePositive(lowerBound);
    Scalar withoutUnit = Unprotect.withoutUnit(lowerBound);
    Scalar bump = Power.of(10, Ceiling.FUNCTION.apply(Log10.FUNCTION.apply(withoutUnit)));
    return Quantity.of(bump, QuantityUnit.of(lowerBound));
  }
}
