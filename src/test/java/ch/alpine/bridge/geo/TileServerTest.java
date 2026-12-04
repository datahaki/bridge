// code by jph
package ch.alpine.bridge.geo;

import org.junit.jupiter.api.Test;

class TileServerTest {
  @Test
  void test() {
    TilePixel tilePixel = new TilePixel(new Tile(0, 0, 0), 256, 0, 0);
    tilePixel.shiftClip(255, 255);
  }
}
