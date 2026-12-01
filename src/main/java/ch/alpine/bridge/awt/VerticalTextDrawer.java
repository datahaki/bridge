// code by gemini
package ch.alpine.bridge.awt;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

public enum VerticalTextDrawer {
  ;
  private record LayoutMetrics(List<TextLayout> layouts, double totalHeight, double widestLine) {
  }

  public static void draw(Graphics g, List<String> lines, Rectangle2D bounds, float defaultFontSize) {
    draw(g, lines, bounds, defaultFontSize, false);
  }

  public static void draw(Graphics g, List<String> lines, Rectangle2D bounds, float defaultFontSize, boolean rotate90) {
    if (lines.isEmpty() || bounds.getWidth() <= 0 || bounds.getHeight() <= 0 || defaultFontSize <= 0)
      return;
    Graphics2D graphics = (Graphics2D) g;
    FontRenderContext frc = graphics.getFontRenderContext();
    Font baseFont = graphics.getFont();
    double maxAllowedWidth = rotate90 ? bounds.getHeight() : bounds.getWidth();
    double maxAllowedHeight = rotate90 ? bounds.getWidth() : bounds.getHeight();
    float fontSize = defaultFontSize;
    LayoutMetrics measured = measure(lines, baseFont.deriveFont(fontSize), frc);
    while (fontSize > 1f && (measured.totalHeight() > maxAllowedHeight || measured.widestLine() > maxAllowedWidth)) {
      fontSize = Math.max(1f, fontSize - 0.5f);
      measured = measure(lines, baseFont.deriveFont(fontSize), frc);
    }
    Shape previousClip = graphics.getClip();
    AffineTransform previousTransform = graphics.getTransform();
    try {
      graphics.clip(bounds);
      if (rotate90) {
        graphics.translate(bounds.getX() + measured.totalHeight(), bounds.getY());
        graphics.rotate(Math.toRadians(90));
        float y = 0;
        for (TextLayout layout : measured.layouts()) {
          y += layout.getAscent();
          layout.draw(graphics, 0, y);
          y += layout.getDescent() + layout.getLeading();
        }
      } else {
        float y = (float) bounds.getY();
        for (TextLayout layout : measured.layouts()) {
          y += layout.getAscent();
          layout.draw(graphics, (float) bounds.getX(), y);
          y += layout.getDescent() + layout.getLeading();
        }
      }
    } finally {
      graphics.setTransform(previousTransform);
      graphics.setClip(previousClip);
    }
  }

  private static LayoutMetrics measure(List<String> lines, Font font, FontRenderContext frc) {
    List<TextLayout> layouts = new ArrayList<>(lines.size());
    double totalHeight = 0;
    double widestLine = 0;
    for (String line : lines) {
      String effective = line.isEmpty() ? " " : line;
      TextLayout layout = new TextLayout(effective, font, frc);
      layouts.add(layout);
      totalHeight += layout.getAscent() + layout.getDescent() + layout.getLeading();
      widestLine = Math.max(widestLine, layout.getAdvance());
    }
    return new LayoutMetrics(layouts, totalHeight, widestLine);
  }
}
