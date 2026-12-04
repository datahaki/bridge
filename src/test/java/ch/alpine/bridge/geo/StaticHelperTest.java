// code by jph
package ch.alpine.bridge.geo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.awt.Rectangle;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

class StaticHelperTest {
  @Test
  void testCbb_Center() {
    TilePixel tilePixel = new TilePixel(new Tile(0, 0, 0), 256, 0, 0);
    CoordinateBoundingBox cbb = StaticHelper.cbb_center(tilePixel, new Rectangle(0, 0, 256, 256));
    assertEquals(cbb.clip(0).min(), cbb.clip(0).max().negate());
    assertEquals(cbb.clip(1).min(), cbb.clip(1).max().negate());
  }

  @Test
  void testCbb_Center1() {
    TilePixel tilePixel = new TilePixel(new Tile(5, 3, 4), 256, 5, 6);
    CoordinateBoundingBox cbb = StaticHelper.cbb_center(tilePixel, new Rectangle(3, 8, 1, 1));
    assertFalse(cbb.clip(0).isNonDegenerate());
    assertFalse(cbb.clip(1).isNonDegenerate());
  }
}
