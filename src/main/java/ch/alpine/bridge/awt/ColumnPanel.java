// code by jph
package ch.alpine.bridge.awt;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JPanel;

/** collection of variable size components aligned in a single column */
public final class ColumnPanel extends JPanel {
  private final GridBagConstraints gridBagConstraints = new GridBagConstraints();

  public ColumnPanel() {
    super(new GridBagLayout());
    gridBagConstraints.fill = GridBagConstraints.BOTH; // GridBagConstraints.HORIZONTAL;
    gridBagConstraints.gridwidth = 1; // every row consists of 1 component
    gridBagConstraints.weightx = 1; // every row may stretch to the max
    gridBagConstraints.weighty = 1; // every row may stretch to the max
    gridBagConstraints.gridx = 0; // x position of component in grid is always 0
    setOpaque(false);
  }

  @Override
  public Component add(Component component) {
    ++gridBagConstraints.gridy; // initially -1
    add(component, gridBagConstraints);
    return component;
  }
}
// public final class ColumnPanel extends JPanel {
// private final GridBagConstraints gridBagConstraints = new GridBagConstraints();
//
// public ColumnPanel() {
// super(new GridBagLayout());
// gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
// gridBagConstraints.gridwidth = 1;
// gridBagConstraints.weightx = 1;
// gridBagConstraints.weighty = 0;
// gridBagConstraints.gridx = 0;
// setOpaque(false);
// }
//
// @Override
// public Component add(Component component) {
// GridBagConstraints gbc = (GridBagConstraints) gridBagConstraints.clone();
// gbc.gridy = ++gridBagConstraints.gridy;
// super.add(component, gbc);
// return component;
// }
//
// public void finish() {
// GridBagConstraints gbc = new GridBagConstraints();
// gbc.gridx = 0;
// gbc.gridy = ++gridBagConstraints.gridy;
// gbc.weightx = 1;
// gbc.weighty = 1;
// gbc.fill = GridBagConstraints.BOTH;
// super.add(Box.createVerticalGlue(), gbc);
// }
// }
