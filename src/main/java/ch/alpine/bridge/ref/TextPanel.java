// code by jph
package ch.alpine.bridge.ref;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Objects;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;

/** ENTER triggers update */
class TextPanel extends FieldPanel {
  protected static final String BUTTON_SEEK = "?";
  /** magic constant defined by java */
  private static final String KEY_INSERT_BREAK = "insert-break";
  // ---
  private final JTextArea jTextArea;

  protected TextPanel(FieldWrap fieldWrap, Object value) {
    super(fieldWrap);
    jTextArea = Objects.isNull(value) //
        ? new JTextArea()
        : new JTextArea(fieldWrap.toString(value));
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    // UndoManager undoManager = new UndoManager();
    // jTextArea.getDocument().addUndoableEditListener(undoManager);
    jTextArea.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == KeyEvent.VK_ENTER && //
            keyEvent.getModifiersEx() == 0)
          nofifyIfValid(jTextArea.getText());
      }
    });
    {
      InputMap inputMap = jTextArea.getInputMap();
      inputMap.put(KeyStroke.getKeyStroke("ENTER"), "none");
    }
    {
      InputMap inputMap = jTextArea.getInputMap(JComponent.WHEN_FOCUSED);
      ActionMap actionMap = jTextArea.getActionMap();
      inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK), KEY_INSERT_BREAK);
      Action action = new AbstractAction() {
        @Override
        public void actionPerformed(ActionEvent e) {
          jTextArea.replaceSelection("\n");
        }
      };
      actionMap.put(KEY_INSERT_BREAK, action);
    }
    // {
    // for (Object key : actionMap.allKeys()) {
    // System.out.println("Key: " + key.toString());
    // Action action = actionMap.get(key);
    // if (action != null) {
    // System.out.println(" Action Class: " + action.getClass().getName());
    // // If you want to see the action name
    // System.out.println(" Action Name: " + action.getValue(Action.NAME));
    // } else {
    // System.out.println(" Action is null");
    // }
    // }
    // }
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
