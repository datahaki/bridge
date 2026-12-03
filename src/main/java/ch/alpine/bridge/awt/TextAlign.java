// code by gemini
package ch.alpine.bridge.awt;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

public enum TextAlign {
  CENTER(0.5, 0),
  WEST(1.0, 0),
  EAST(0.0, 0),
  NORTH(0.5, -1),
  SOUTH(0.5, 1),
  SW(1.0, 1),
  SE(0.0, 1),
  NW(1.0, -1),
  NE(0.0, -1);

  private final double xFactor;
  private final int vDir;

  TextAlign(double xFactor, int vDir) {
    this.xFactor = xFactor;
    this.vDir = vDir;
  }

  private double dx(FontMetrics fontMetrics, String string) {
    return -fontMetrics.stringWidth(string) * xFactor;
  }

  private double dy(FontMetrics fontMetrics) {
    return switch (vDir) {
    case -1 -> -fontMetrics.getDescent();
    case 1 -> fontMetrics.getAscent();
    default -> (fontMetrics.getAscent() - fontMetrics.getDescent()) * 0.5;
    };
  }

  Point2D offset(FontMetrics fontMetrics, String string) {
    return new Point2D.Double(dx(fontMetrics, string), dy(fontMetrics));
  }

  public Point2D point(Graphics graphics, String string, Point2D point2d) {
    return point(graphics.getFontMetrics(), string, point2d);
  }

  public Point2D point(FontMetrics fontMetrics, String string, Point2D point2d) {
    return new Point2D.Double( //
        point2d.getX() + dx(fontMetrics, string), //
        point2d.getY() + dy(fontMetrics));
  }

  public void draw(Graphics graphics, String string, Point2D point2d) {
    FontMetrics fontMetrics = graphics.getFontMetrics();
    double x = point2d.getX() + dx(fontMetrics, string);
    double y = point2d.getY() + dy(fontMetrics);
    ((Graphics2D) graphics).drawString(string, (float) x, (float) y);
  }
}
