// code by jph
package ch.alpine.bridge.ref;

import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Objects;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;

/** ENTER triggers update but does not change text
 * SHIFT+ENTER gives a line break */
// TODO TAB should go to next field
class TextPanel extends FieldPanel {
  /** magic constant defined by java */
  private static final String KEY_INSERT_BREAK = "insert-break";
  private static final String KEY_SUBMIT = "submit-text";
  private final JTextArea jTextArea;

  protected TextPanel(FieldWrap fieldWrap, Object value) {
    super(fieldWrap);
    jTextArea = Objects.isNull(value) //
        ? new JTextArea()
        : new JTextArea(fieldWrap.toString(value));
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    jTextArea.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
    jTextArea.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
    jTextArea.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == KeyEvent.VK_ENTER && //
            keyEvent.getModifiersEx() == 0) {
          keyEvent.consume();
          notifyIfValid(jTextArea.getText());
        }
      }
    });
    configureEnterKeys();
  }

  private void configureEnterKeys() {
    InputMap inputMap = jTextArea.getInputMap(JComponent.WHEN_FOCUSED);
    ActionMap actionMap = jTextArea.getActionMap();
    KeyStroke enter = KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0);
    KeyStroke shiftEnter = KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK);
    Object existingEnterKey = inputMap.get(enter);
    String submitKey = Objects.nonNull(existingEnterKey) ? existingEnterKey.toString() : KEY_SUBMIT;
    if (KEY_INSERT_BREAK.equals(submitKey))
      submitKey = KEY_SUBMIT;
    actionMap.put(submitKey, new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        notifyIfValid(jTextArea.getText());
      }
    });
    for (InputMap map = inputMap; Objects.nonNull(map); map = map.getParent())
      if (Objects.nonNull(map.get(enter)))
        map.put(enter, submitKey);
    inputMap.put(enter, submitKey);
    inputMap.put(shiftEnter, KEY_INSERT_BREAK);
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
  protected final void notifyIfValid(String string) {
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
