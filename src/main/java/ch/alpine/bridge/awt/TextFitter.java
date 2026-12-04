// code by gemini
package ch.alpine.bridge.awt;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public enum TextFitter {
  ;
  public static void draw(Graphics g, String text, Rectangle rect, float _maxFontSize) {
    Graphics2D graphics = (Graphics2D) g;
    Font font = graphics.getFont();
    int maxFontSize = (int) _maxFontSize;
    int upper = Math.max(1, maxFontSize);
    int lower = 1;
    int bestSize = 1;
    List<String> bestLines = List.of();
    try {
      while (lower <= upper) {
        int mid = lower + (upper - lower) / 2;
        graphics.setFont(font.deriveFont((float) mid));
        FontMetrics fontMetrics = graphics.getFontMetrics();
        List<String> lines = layoutLines(text, fontMetrics, rect.width);
        int totalHeight = lines.size() * fontMetrics.getHeight();
        if (!lines.isEmpty() && //
            totalHeight <= rect.height && //
            fitsWidth(lines, fontMetrics, rect.width)) {
          bestSize = mid;
          bestLines = lines;
          lower = mid + 1;
        } else {
          upper = mid - 1;
        }
      }
      graphics.setFont(font.deriveFont((float) bestSize));
      FontMetrics fontMetrics = graphics.getFontMetrics();
      // int blockHeight = bestLines.size() * fm.getHeight();
      int y = rect.y + fontMetrics.getAscent();
      // + Math.max(0, (rect.height - blockHeight) / 2)
      for (String line : bestLines) {
        graphics.drawString(line, rect.x, y);
        y += fontMetrics.getHeight();
      }
    } finally {
      graphics.setFont(font);
    }
  }

  private static List<String> layoutLines(String text, FontMetrics fontMetrics, int maxWidth) {
    List<String> lines = new ArrayList<>();
    for (String paragraph : text.split("\n", -1)) {
      StringBuilder line = new StringBuilder();
      for (String token : paragraph.split(" +")) {
        if (token.isEmpty())
          continue;
        if (line.length() == 0)
          line.append(token);
        else //
        if (fontMetrics.stringWidth(line + " " + token) <= maxWidth)
          line.append(" ").append(token);
        else {
          lines.add(line.toString());
          line.setLength(0);
          line.append(token);
        }
      }
      if (line.length() > 0)
        lines.add(line.toString());
    }
    return lines;
  }

  private static boolean fitsWidth(List<String> lines, FontMetrics fontMetrics, int maxWidth) {
    for (String line : lines)
      if (fontMetrics.stringWidth(line) > maxWidth)
        return false;
    return true;
  }
}
