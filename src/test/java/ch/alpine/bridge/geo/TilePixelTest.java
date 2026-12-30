// code by jph
package ch.alpine.bridge.geo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.qty.UnitSystem;
import ch.alpine.tensor.sca.Chop;

class TilePixelTest {
  @Test
  void test() {
    TilePixel tilePixel = TilePixel.from(0, 256, RealScalar.of(0), RealScalar.of(0)).orElseThrow();
    TilePixel tileExpec = new TilePixel(new Tile(0, 0, 0), 256, 128, 128);
    assertEquals(tileExpec, tilePixel);
  }

  @Test
  void testAspe9() {
    Scalar lon = SI.DEGREES.equipWithUnit(-0.762800);
    Scalar lat = SI.DEGREES.equipWithUnit(38.343373);
    TilePixel tileP1 = TilePixel.from(9, 256, lon, lat).orElseThrow();
    assertEquals(tileP1.tile().x(), 254);
    assertEquals(tileP1.tile().y(), 196);
  }

  @Test
  void testAspe() {
    Scalar lon = SI.DEGREES.equipWithUnit(-0.762800);
    Scalar lat = SI.DEGREES.equipWithUnit(38.343373);
    TilePixel tileP1 = TilePixel.from(17, 256, lon, lat).orElseThrow();
    Tensor coords = tileP1.lon_lat();
    Tensor expect = Tensors.of(lon, lat).maps(UnitSystem.SI());
    Chop._05.requireClose(coords, expect);
    TilePixel tileP2 = TilePixel.from(17, 256, Tensors.of(lon, lat)).orElseThrow();
    assertEquals(tileP1, tileP2);
    TilePixel tileP3 = tileP2.from(Tensors.of(lon, lat)).orElseThrow();
    assertEquals(tileP1, tileP3);
    TilePixel tileP4 = tileP1.widIncr(-256, 19).orElseThrow();
    assertEquals(tileP4.tile().z(), 16);
    TilePixel tileP5 = tileP4.widIncr(+256, 19).orElseThrow();
    assertEquals(tileP5.tile().z(), 17);
  }

  @Test
  void testZoomOut() {
    TilePixel tilePixel = new TilePixel(new Tile(13, 11, 22), 256, 1, 3);
    Optional<TilePixel> optional = tilePixel.zoomOut();
    TilePixel result = optional.orElseThrow();
    // TilePixel[tile=Tile[z=12, x=5, y=11], wid=512, pix=257, piy=3]
    TilePixel expect = new TilePixel(new Tile(12, 5, 11), 512, 257, 3);
    assertEquals(result, expect);
    Scalar lat_center = expect.lat_center();
    Tensor lon_lat_center = expect.lon_lat_center();
    assertEquals(lat_center, lon_lat_center.Get(1));
  }

  @Test
  void testNoCanDo() {
    Scalar lon = SI.DEGREES.equipWithUnit(-0.762800);
    Scalar lat = SI.DEGREES.equipWithUnit(87.343373);
    Optional<TilePixel> optional = TilePixel.from(17, 256, lon, lat);
    assertTrue(optional.isEmpty());
  }

  @Test
  void testZoomOutNo() {
    TilePixel tilePixel = new TilePixel(new Tile(0, 0, 0), 256, 128, 128);
    Optional<TilePixel> optional = tilePixel.zoomOut();
    assertFalse(optional.isPresent());
  }

  @Test
  void testZeros() {
    Tensor coords = new TilePixel(new Tile(0, 0, 0), 256, 128, 128).lon_lat();
    Tolerance.CHOP.requireAllZero(coords); // lon
  }

  @Test
  void testWest() {
    Tensor coords = new TilePixel(new Tile(0, 0, 0), 256, 0, 128).lon_lat();
    Tolerance.CHOP.requireClose(coords, Tensors.vector(-Math.PI, 0));
  }

  @Test
  void testEast() {
    Tensor coords = new TilePixel(new Tile(0, 0, 0), 256, 256, 128).lon_lat();
    Tolerance.CHOP.requireClose(coords, Tensors.vector(Math.PI, 0));
  }

  @Test
  void testFracRes() {
    assertEquals(new TilePixel(new Tile(0, 0, 0), 256, 1, 3).fractionalResolution(), RealScalar.of(0));
    assertEquals(new TilePixel(new Tile(0, 0, 0), 512, 1, 3).fractionalResolution(), RealScalar.of(1));
    assertEquals(new TilePixel(new Tile(0, 0, 0), 128, 1, 3).fractionalResolution(), RealScalar.of(-0.5));
    assertEquals(new TilePixel(new Tile(13, 11, 22), 256, 1, 3).fractionalResolution(), RealScalar.of(13));
    assertEquals(new TilePixel(new Tile(13, 11, 22), 256 + 128, 1, 3).fractionalResolution(), RealScalar.of(13.5));
  }

  @Test
  void testHiLo() {
    Tensor coordsHi = new TilePixel(new Tile(19, 0, 0), 256, 0, 0).lon_lat();
    Tensor coordsLo = new TilePixel(new Tile(0, 0, 0), 256, 0, 256).lon_lat();
    Chop._10.requireClose(coordsHi.Get(1), coordsLo.Get(1).negate());
  }
}
