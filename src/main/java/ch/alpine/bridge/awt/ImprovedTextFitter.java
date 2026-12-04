// code by gemini
package ch.alpine.bridge.awt;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class ImprovedTextFitter {
  public static void drawFittedText(String text, Rectangle rect, Graphics2D g2, int maxFontSize) {
    Font originalFont = g2.getFont();
    int upper = Math.max(1, maxFontSize);
    int lower = 1;
    int bestSize = 1;
    List<String> bestLines = List.of();
    try {
      while (lower <= upper) {
        int mid = lower + (upper - lower) / 2;
        g2.setFont(originalFont.deriveFont((float) mid));
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = layoutLines(text, fm, rect.width);
        int totalHeight = lines.size() * fm.getHeight();
        if (!lines.isEmpty() && totalHeight <= rect.height && fitsWidth(lines, fm, rect.width)) {
          bestSize = mid;
          bestLines = lines;
          lower = mid + 1;
        } else {
          upper = mid - 1;
        }
      }
      g2.setFont(originalFont.deriveFont((float) bestSize));
      FontMetrics fm = g2.getFontMetrics();
      int blockHeight = bestLines.size() * fm.getHeight();
      int y = rect.y + Math.max(0, (rect.height - blockHeight) / 2) + fm.getAscent();
      for (String line : bestLines) {
        g2.drawString(line, rect.x, y);
        y += fm.getHeight();
      }
    } finally {
      g2.setFont(originalFont);
    }
  }

  private static List<String> layoutLines(String text, FontMetrics fm, int maxWidth) {
    List<String> lines = new ArrayList<>();
    String[] paragraphs = text.split("\n", -1);
    for (String paragraph : paragraphs) {
      String[] tokens = paragraph.split(" +");
      StringBuilder line = new StringBuilder();
      for (String token : tokens) {
        if (token.isEmpty()) {
          continue;
        }
        if (line.length() == 0) {
          line.append(token);
        } else if (fm.stringWidth(line + " " + token) <= maxWidth) {
          line.append(" ").append(token);
        } else {
          lines.add(line.toString());
          line.setLength(0);
          line.append(token);
        }
      }
      if (line.length() > 0) {
        lines.add(line.toString());
      }
    }
    return lines;
  }

  private static boolean fitsWidth(List<String> lines, FontMetrics fm, int maxWidth) {
    for (String line : lines) {
      if (fm.stringWidth(line) > maxWidth) {
        return false;
      }
    }
    return true;
  }
}
