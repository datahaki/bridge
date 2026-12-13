// code by jph
package ch.alpine.bridge.fig;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

class CbbFitTest {
  @Test
  void testRatio2() {
    Tensor a = Tensors.fromString("{3[m],4[m]}");
    Tensor b = Tensors.vector(200, 400);
    Tensor r1 = CbbFit.inside(a, b).orElseThrow();
    assertEquals(r1, Tensors.of(RealScalar.of(200), Rational.of(800, 3)));
    Tensor r2 = CbbFit.outside(a, b).orElseThrow();
    assertEquals(r2, Tensors.fromString("{300, 400}"));
  }
}
