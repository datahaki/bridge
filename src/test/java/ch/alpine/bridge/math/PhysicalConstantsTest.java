// code by jph
package ch.alpine.bridge.math;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.chq.ExactScalarQ;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.qty.Quantity;

class PhysicalConstantsTest {
  @Test
  void test() {
    Scalar scalar = PhysicalConstants.of("BohrRadius");
    Tolerance.CHOP.requireClose(scalar, Quantity.of(0.0529177210903, "nm"));
  }

  @Test
  void testExact() {
    ExactScalarQ.require(PhysicalConstants.of("na"));
    ExactScalarQ.require(PhysicalConstants.of("e"));
  }

  @Test
  void testKes() {
    Collection<String> collection = PhysicalConstants.keys();
    assertTrue(6 < collection.size());
  }
}
