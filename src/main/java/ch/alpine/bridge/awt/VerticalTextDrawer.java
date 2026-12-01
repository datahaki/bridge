// code by gemini
package ch.alpine.bridge.awt;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

public class VerticalTextDrawer {
  private record LayoutMetrics(List<TextLayout> layouts, double totalHeight, double widestLine) {
  }

  public static void drawVerticalStrings(Graphics2D g2d, List<String> lines, Rectangle2D bounds, float defaultFontSize, boolean rotate90) {
    if (lines.isEmpty() || bounds.getWidth() <= 0 || bounds.getHeight() <= 0 || defaultFontSize <= 0) {
      return;
    }
    FontRenderContext frc = g2d.getFontRenderContext();
    Font baseFont = g2d.getFont();
    double maxAllowedWidth = rotate90 ? bounds.getHeight() : bounds.getWidth();
    double maxAllowedHeight = rotate90 ? bounds.getWidth() : bounds.getHeight();
    float fontSize = defaultFontSize;
    LayoutMetrics measured = measure(lines, baseFont.deriveFont(fontSize), frc);
    while (fontSize > 1f && (measured.totalHeight() > maxAllowedHeight || measured.widestLine() > maxAllowedWidth)) {
      fontSize = Math.max(1f, fontSize - 0.5f);
      measured = measure(lines, baseFont.deriveFont(fontSize), frc);
    }
    Shape previousClip = g2d.getClip();
    AffineTransform previousTransform = g2d.getTransform();
    try {
      g2d.clip(bounds);
      if (rotate90) {
        g2d.translate(bounds.getX() + measured.totalHeight(), bounds.getY());
        g2d.rotate(Math.toRadians(90));
        float y = 0;
        for (TextLayout layout : measured.layouts()) {
          y += layout.getAscent();
          layout.draw(g2d, 0, y);
          y += layout.getDescent() + layout.getLeading();
        }
      } else {
        float y = (float) bounds.getY();
        for (TextLayout layout : measured.layouts()) {
          y += layout.getAscent();
          layout.draw(g2d, (float) bounds.getX(), y);
          y += layout.getDescent() + layout.getLeading();
        }
      }
    } finally {
      g2d.setTransform(previousTransform);
      g2d.setClip(previousClip);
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
