// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import ch.alpine.bridge.awt.TextAlign;
import ch.alpine.bridge.col.ColorPair;
import ch.alpine.bridge.fig.BaseShowable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.gfx.TextContour;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.CoordinateBounds;

public class StringPlot extends BaseShowable {
  private static final Font FONT = new Font(Font.DIALOG, Font.BOLD, 12);

  public record StringItem(Tensor pos, Font font, String string) implements Serializable {
    // deliberate
    public static StringItem of(Tensor pos, Font font, String string) {
      return new StringItem(pos, font, string);
    }

    public static StringItem of(Tensor pos, String string) {
      return new StringItem(pos, FONT, string);
    }
  }

  public static StringPlot of(List<StringItem> list) {
    return new StringPlot(list);
  }

  // ---
  private final List<StringItem> list;

  private StringPlot(List<StringItem> list) {
    this.list = list;
  }

  @Override
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    ColorPair colorPair = new ColorPair(getColor(), new Color(255, 255, 255, 192));
    for (StringItem stringItem : list) {
      graphics.setFont(stringItem.font);
      String string = stringItem.string;
      Point2D point2d = showableConfig.model2point(stringItem.pos);
      Point2D center = TextAlign.CENTER.point(graphics, string, point2d);
      TextContour textContour = TextContour.of(graphics);
      textContour.draw( //
          colorPair, //
          string, //
          center.getX(), //
          center.getY());
    }
  }

  @Override
  public Optional<CoordinateBoundingBox> fullPlotRange() {
    return list.isEmpty() //
        ? Optional.empty()
        : Optional.of(CoordinateBounds.of(Tensor.of(list.stream().map(StringItem::pos), list.size())));
  }
}
