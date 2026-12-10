// code by jph
package ch.alpine.bridge.geo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HexFormat;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.CoordinateBounds;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.UniformDistribution;
import ch.alpine.tensor.sca.Clips;

class TileTest {
  @Test
  void test() {
    assertEquals(HexFormat.of().toHexDigits(63), "0000003f");
    assertEquals(HexFormat.of().toHexDigits(63L), "000000000000003f");
  }

  @Test
  void testLatLon() {
    Tile tile = new Tile(0, 0, 0);
    Tensor polygon = tile.quad();
    CoordinateBoundingBox cbb1 = CoordinateBounds.of(polygon);
    Tolerance.CHOP.requireClose(cbb1.clip(0).length(), Pi.TWO);
    Tolerance.CHOP.requireClose(cbb1.clip(1).length(), RealScalar.of(2.968844459490665));
    CoordinateBoundingBox cbb2 = tile.cbb();
    assertEquals(cbb1, cbb2);
    assertEquals(tile.children().size(), 4);
  }

  @Test
  void testParent() {
    Tile par = new Tile(0, 0, 0);
    for (Tile tile : par.children())
      assertEquals(tile.parent(), par);
    assertThrows(Exception.class, () -> par.parent());
  }

  @Test
  void testThrows() {
    Tile tile = new Tile(0, 0, 0);
    tile.toString();
    assertThrows(Exception.class, () -> new Tile(-1, 0, 0));
    assertThrows(Exception.class, () -> new Tile(0, 1, 0));
    assertThrows(Exception.class, () -> new Tile(0, 0, 1));
  }

  @RepeatedTest(20)
  void testBlub(RepetitionInfo repetitionInfo) {
    int z = repetitionInfo.getCurrentRepetition() - 1;
    Scalar max = TilePixel.LAT_DOMAIN.max();
    int wid = 256;
    Scalar lon = RandomVariate.of(UniformDistribution.of(Clips.absolute(Pi.VALUE)));
    {
      TilePixel tilePixel = TilePixel.from(z, wid, Tensors.of(lon, max)).orElseThrow();
      assertEquals(tilePixel.piy(), 0);
      assertEquals(tilePixel.tile().y(), 0);
    }
    {
      TilePixel tilePixel = TilePixel.from(z, wid, Tensors.of(lon, max.negate())).orElseThrow();
      assertEquals(tilePixel.piy(), 255);
      assertEquals(tilePixel.tile().y(), Tile.maxInclusive(z));
    }
  }
}
