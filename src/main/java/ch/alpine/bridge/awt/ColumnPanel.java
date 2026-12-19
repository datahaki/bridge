// code by jph
package ch.alpine.bridge.awt;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/** collection of variable size components aligned in a single column */
public final class ColumnPanel extends JPanel implements Scrollable {
  public ColumnPanel() {
    super(new GridBagLayout());
    setOpaque(false);
  }

  @Override
  public Component add(Component component) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = getComponentCount();
    gbc.weightx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.NORTHWEST;
    super.add(component, gbc);
    return component;
  }

  @Override
  public Dimension getMinimumSize() {
    Dimension d = super.getMinimumSize();
    return new Dimension(0, d.height);
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return getPreferredSize();
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
    return 16;
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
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

  @Override
  public String toString() {
    return "ColumnPanel[" + super.toString() + "]";
  }
}
