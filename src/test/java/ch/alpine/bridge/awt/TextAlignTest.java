// code by jph
package ch.alpine.bridge.awt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TextAlignTest {
  private static Graphics2D graphics;

  @BeforeAll
  static void here() {
    BufferedImage bufferedImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
    graphics = bufferedImage.createGraphics();
  }

  @ParameterizedTest
  @EnumSource
  void test(TextAlign textAlign) {
    textAlign.draw(graphics, "asd", new Point(-3, -4));
  }

  @Test
  void ordinal() {
    assertEquals(TextAlign.values().length, 9);
  }

  @Test
  void testSameY0() {
    List<TextAlign> list = List.of(TextAlign.NORTH, TextAlign.NE, TextAlign.NW);
    long count = list.stream() //
        .map(ta -> ta.point(graphics, "123gW", new Point(-13, -14))) //
        .mapToDouble(Point2D::getY) //
        .distinct().count();
    assertEquals(count, 1);
  }

  @Test
  void testSameY1() {
    List<TextAlign> list = List.of(TextAlign.CENTER, TextAlign.EAST, TextAlign.WEST);
    long count = list.stream() //
        .map(ta -> ta.point(graphics, "123gW", new Point(-13, -14))) //
        .mapToDouble(Point2D::getY) //
        .distinct().count();
    assertEquals(count, 1);
  }

  @Test
  void testSameY2() {
    List<TextAlign> list = List.of(TextAlign.SOUTH, TextAlign.SE, TextAlign.SW);
    long count = list.stream() //
        .map(ta -> ta.point(graphics, "123gW", new Point(-13, -14))) //
        .mapToDouble(Point2D::getY) //
        .distinct().count();
    assertEquals(count, 1);
  }

  @Test
  void testSameX0() {
    List<TextAlign> list = List.of(TextAlign.EAST, TextAlign.NE, TextAlign.SE);
    long count = list.stream() //
        .map(ta -> ta.point(graphics, "123gW", new Point(-13, -14))) //
        .mapToDouble(Point2D::getX) //
        .distinct().count();
    assertEquals(count, 1);
  }

  @Test
  void testSameX1() {
    List<TextAlign> list = List.of(TextAlign.CENTER, TextAlign.NORTH, TextAlign.SOUTH);
    long count = list.stream() //
        .map(ta -> ta.point(graphics, "123gW", new Point(-13, -14))) //
        .mapToDouble(Point2D::getX) //
        .distinct().count();
    assertEquals(count, 1);
  }

  @Test
  void testSameX2() {
    List<TextAlign> list = List.of(TextAlign.WEST, TextAlign.NW, TextAlign.SW);
    long count = list.stream() //
        .map(ta -> ta.point(graphics, "123gW", new Point(-13, -14))) //
        .mapToDouble(Point2D::getX) //
        .distinct().count();
    assertEquals(count, 1);
  }

  @AfterAll
  static void dispose() {
    graphics.dispose();
  }
}
