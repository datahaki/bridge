// code by jph
package ch.alpine.bridge.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.mat.re.Pivots;

class FlagSetTest {
  @Test
  void test() {
    FlagSet<Pivots> flagSet = FlagSet.allOf(Pivots.class);
    assertTrue(flagSet.contains(Pivots.ARGMAX_ABS));
    flagSet.clear();
    assertFalse(flagSet.contains(Pivots.ARGMAX_ABS));
    flagSet.toString();
  }
}
