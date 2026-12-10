// code by jph
package ch.alpine.bridge.awt;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.geom.Point2D;

public record TextAlignPoint(TextAlign textAlign, int pix, int piy) {
  public Point2D point(Graphics graphics, String string) {
    return textAlign.point(graphics, string, new Point(pix, piy));
  }

  public void draw(Graphics graphics, String string) {
    textAlign.draw(graphics, string, new Point(pix, piy));
  }
}
