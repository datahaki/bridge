// code by jph
package ch.alpine.bridge.awt;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

public enum TextAlign {
  CENTER {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double( //
          -fontMetrics.stringWidth(string) * 0.5, //
          (fontMetrics.getAscent() - fontMetrics.getDescent()) * 0.5);
    }
  },
  WEST {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double( //
          -fontMetrics.stringWidth(string), //
          (fontMetrics.getAscent() - fontMetrics.getDescent()) * 0.5);
    }
  },
  EAST {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double(0, (fontMetrics.getAscent() - fontMetrics.getDescent()) * 0.5);
    }
  },
  NORTH {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double( //
          -fontMetrics.stringWidth(string) * 0.5, //
          -fontMetrics.getDescent());
    }
  },
  SOUTH {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double( //
          -fontMetrics.stringWidth(string) * 0.5, //
          fontMetrics.getAscent());
    }
  },
  SW {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double( //
          -fontMetrics.stringWidth(string), //
          fontMetrics.getAscent());
    }
  },
  SE {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double(0, fontMetrics.getAscent());
    }
  },
  NW {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double( //
          -fontMetrics.stringWidth(string), //
          -fontMetrics.getDescent());
    }
  },
  NE {
    @Override
    Point2D offset(FontMetrics fontMetrics, String string) {
      return new Point2D.Double(0, -fontMetrics.getDescent());
    }
  };

  abstract Point2D offset(FontMetrics fontMetrics, String string);

  public Point2D point(Graphics graphics, String string, Point2D point2d) {
    return point(graphics.getFontMetrics(), string, point2d);
  }

  public Point2D point(FontMetrics fontMetrics, String string, Point2D point2d) {
    Point2D offset = offset(fontMetrics, string);
    return new Point2D.Double( //
        point2d.getX() + offset.getX(), //
        point2d.getY() + offset.getY());
  }

  public void draw(Graphics graphics, String string, Point2D point2d) {
    Point2D point = point(graphics, string, point2d);
    ((Graphics2D) graphics).drawString(string, (float) point.getX(), (float) point.getY());
  }
}
