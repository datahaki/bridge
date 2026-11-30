// code by legion
package ch.alpine.bridge.fig.grd;

import java.awt.Graphics2D;
import java.awt.Point;

import ch.alpine.bridge.awt.TextAlign;

/** y-axis with labels left of axis */
class AxisYL extends AxisY {
  public AxisYL(AxisOptions axisOptions) {
    super(axisOptions);
  }

  @Override
  protected void drawAxisTick(Graphics2D graphics, Point point, int pixel) {
    graphics.drawLine(point.x - 2, pixel, point.x - 1, pixel);
  }

  @Override
  int stringx(int x) {
    return x - GAP;
  }

  @Override
  TextAlign textAlign() {
    return TextAlign.WEST;
  }
}
