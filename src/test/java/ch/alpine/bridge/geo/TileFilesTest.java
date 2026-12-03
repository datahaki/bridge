// code by jph
package ch.alpine.bridge.geo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.awt.Rectangle;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Chop;

class TileFilesTest {
  @RepeatedTest(20)
  void testBlub(RepetitionInfo repetitionInfo) {
    int z = repetitionInfo.getCurrentRepetition() - 1;
    int mx = Tile.maxInclusive(z);
    TilePixel tilePixel = new TilePixel(new Tile(z, mx, mx), 256 * 2, 511, 511);
    long absx = tilePixel.absX();
    assertEquals(absx, tilePixel.absY());
    long asd = (1L << (z + 9)) - 1;
    assertEquals(absx, asd);
    assertEquals(absx, (int) asd);
  }

  @RepeatedTest(19)
  void testZeroZero(RepetitionInfo repetitionInfo) {
    int z = repetitionInfo.getCurrentRepetition();
    int mx = Tile.maxExclusive(z) / 2;
    TilePixel tilePixel = new TilePixel(new Tile(z, mx, mx), 256, 0, 0);
    TilePixel tilePixe2 = new TilePixel(new Tile(z, mx - 1, mx - 1), 256, 255, 255);
    Tensor lon_lat = tilePixel.lon_lat();
    Chop.NONE.requireAllZero(lon_lat);
    Tensor l_centr = tilePixel.lon_lat_center();
    Tensor l_centu = tilePixe2.lon_lat_center();
    Tolerance.CHOP.requireClose(l_centr, l_centu.negate());
  }

  @RepeatedTest(20)
  void testCornersNW(RepetitionInfo repetitionInfo) {
    int z = repetitionInfo.getCurrentRepetition() - 1;
    int mx = Tile.maxInclusive(z);
    int wid = 256;
    TilePixel tilePixelNW = new TilePixel(new Tile(z, 0, 0), wid, 0, 0);
    Tensor l_centrNW = tilePixelNW.lon_lat_center();
    assertEquals(tilePixelNW, TilePixel.from(z, wid, l_centrNW).orElseThrow());
    TilePixel tilePixelSE = new TilePixel(new Tile(z, mx, mx), wid, wid - 1, wid - 1);
    Tensor l_centrSE = tilePixelSE.lon_lat_center();
    assertEquals(tilePixelSE, TilePixel.from(z, wid, l_centrSE).orElseThrow());
    assertEquals(l_centrSE, l_centrNW.negate());
    TilePixel.LAT_DOMAIN.requireInside(l_centrNW.Get(1));
    TilePixel.LAT_DOMAIN.requireInside(l_centrSE.Get(1));
  }

  @Test
  void testCbb_Center() {
    TilePixel tilePixel = new TilePixel(new Tile(0, 0, 0), 256, 0, 0);
    CoordinateBoundingBox cbb = tilePixel.cbb_center(new Rectangle(0, 0, 256, 256));
    assertEquals(cbb.clip(0).min(), cbb.clip(0).max().negate());
    assertEquals(cbb.clip(1).min(), cbb.clip(1).max().negate());
  }

  @Test
  void testCbb_Center1() {
    TilePixel tilePixel = new TilePixel(new Tile(5, 3, 4), 256, 5, 6);
    CoordinateBoundingBox cbb = tilePixel.cbb_center(new Rectangle(3, 8, 1, 1));
    assertFalse(cbb.clip(0).isNonDegenerate());
    assertFalse(cbb.clip(1).isNonDegenerate());
  }
}
