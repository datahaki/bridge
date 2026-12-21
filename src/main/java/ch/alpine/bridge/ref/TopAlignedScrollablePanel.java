// code by gemini
package ch.alpine.bridge.ref;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

public class TopAlignedScrollablePanel extends JPanel implements Scrollable {
  TopAlignedScrollablePanel() {
    super(new BorderLayout());
  }

  private Scrollable delegate() {
    Component north = getComponentCount() > 0 ? getComponent(0) : null;
    return north instanceof Scrollable s ? s : null;
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return getPreferredSize();
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
    Scrollable scrollable = delegate();
    return scrollable != null ? scrollable.getScrollableUnitIncrement(visibleRect, orientation, direction) : 16;
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
    Scrollable scrollable = delegate();
    if (scrollable != null)
      return scrollable.getScrollableBlockIncrement(visibleRect, orientation, direction);
    int extent = orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
    return Math.max(16, extent);
  }

  @Override
  public boolean getScrollableTracksViewportWidth() {
    return true;
  }

  @Override
  public boolean getScrollableTracksViewportHeight() {
    return false;
  }
}
