// code by jph
package ch.alpine.bridge.ref;

import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Objects;

import javax.swing.JComponent;
import javax.swing.JTextArea;

class TextPanel extends FieldPanel {
  protected static final String BUTTON_SEEK = "?";
  // ---
  private final JTextArea jTextArea;

  protected TextPanel(FieldWrap fieldWrap, Object value) {
    super(fieldWrap);
    jTextArea = Objects.isNull(value) //
        ? new JTextArea()
        : new JTextArea(fieldWrap.toString(value));
    jTextArea.setLineWrap(true);
    jTextArea.addKeyListener(new KeyAdapter() {
      
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == KeyEvent.VK_ENTER && //
            keyEvent.getModifiersEx() == InputEvent.SHIFT_DOWN_MASK) {
          nofifyIfValid(jTextArea.getText());
          System.out.println("SHIFT+ENTER pressed");
        }
      }
    });
    // addListener(string -> fallbackValue = string); // WHY!?
  }

  /** @return */
  protected final String getText() {
    return jTextArea.getText();
  }

  /** @param string */
  protected final void setText(String string) {
    jTextArea.setText(string);
  }

  // ---
  // general function
  protected final void nofifyIfValid(String string) {
    if (isValid(string))
      notifyListeners(string);
  }

  // general function
  private boolean isValid(String string) {
    Object object = fieldWrap().toValue(string);
    return Objects.nonNull(object) //
        && fieldWrap().isValidValue(object);
  }

  @Override // from FieldPanel
  public void updateJComponent(Object value) {
    String string = fieldWrap().toString(value);
    jTextArea.setText(string);
  }

  @Override
  public JComponent getJComponent() {
    return jTextArea;
  }
}
