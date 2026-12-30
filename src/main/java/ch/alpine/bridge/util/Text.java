// code by jph
package ch.alpine.bridge.util;

import java.io.Serializable;

/** this serves as a field in a class subject to PanelFieldsEditor
 * to allow the user to insert multi-line text */
public class Text implements Serializable {
  private String string;

  public Text(String string) {
    this.string = string;
  }

  public void clear() {
    string = "";
  }

  @Override
  public boolean equals(Object object) {
    return object instanceof Text text //
        && string == text.string;
  }

  @Override
  public int hashCode() {
    return string.hashCode();
  }

  @Override
  public String toString() {
    return string;
  }
}
