// code by jph
package ch.alpine.bridge.fig.tic;

import java.util.List;
import java.util.stream.IntStream;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.sca.Ceiling;

/** Mathematica also produces ticks with offset 1, i.e.
 * -3,-1,+1,+3, ...
 * 
 * inspired by
 * <a href="https://reference.wolfram.com/language/ref/Ticks.html">Ticks</a> */
// TODO when drawing instead of 1.0E-10 it should be 1E-10
public class TicksLog extends AbstractTicks {
  public static final AbstractTicks INSTANCE = new TicksLog(5, 2);
  // ---
  private final List<Scalar> ratios;

  /** @param denoms in decreasing order */
  private TicksLog(int... denoms) {
    ratios = IntStream.of(denoms) //
        .mapToObj(k -> Rational.of(1, k)) //
        .toList();
  }

  @Override
  Scalar enhancedStep(Scalar lowerBound) {
    Scalar decStep = bumpPreserveUnit(lowerBound);
    Scalar result = ratios.stream() //
        .map(decStep::multiply) //
        .filter(Scalars.greaterEquals(lowerBound)) //
        .findFirst() //
        .orElse(decStep);
    Scalar mapped = Ceiling.FUNCTION.apply(result);
    // IO.println("decStep=" + decStep + " -> " + result + " -> " + mapped);
    return mapped;
  }

  @Override
  public Ticks subTicks() {
    return this; // TODO
  }
}
