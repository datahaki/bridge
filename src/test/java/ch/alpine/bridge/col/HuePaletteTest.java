// code by jph
package ch.alpine.bridge.col;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.col.ColorDataLists;

class HuePaletteTest {
  @ParameterizedTest
  @EnumSource
  void test(ColorDataLists cdl) {
    HuePalette.of(cdl.cyclic());
  }
}
