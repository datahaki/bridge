// code by jph
package ch.alpine.bridge.swing;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import ch.alpine.bridge.ref.util.PanelFieldsEditor;
import ch.alpine.extern.ResourceData;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.num.Boole;

/** Careful:
 * the enum names are used as part of resource locations
 * 
 * somoe images are not suitable for DARK schema
 * 
 * {@link PanelFieldsEditor} */
public enum CheckBoxIcon {
  METRO,
  /** green checkmark in a thin black rectangle */
  BALLIT,
  BALLOT,
  GENTLEFACE,
  LEDGREEN;

  /** @param n pixel width and height */
  public Icon create(int n, boolean selected) {
    String string = String.format("ch/alpine/bridge/ref/checkbox/%s/%d.png", name().toLowerCase(), Boole.intValue(selected));
    return new ImageIcon(ImageResize.DEGREE_3.of(ResourceData.bufferedImage(string), n, n));
  }
}
