// code by jph
package ch.alpine.bridge.awt;

import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.KeyStroke;

/**
 * 
 */
public enum CtrlW {
  ;
  public static void closes(Window window) {
    if (window instanceof JFrame jFrame)
      closes(jFrame);
    else //
    if (window instanceof JDialog jDialog)
      closes(jDialog);
  }

  /** @param jFrame */
  public static void closes(JFrame jFrame) {
    of(jFrame.getRootPane(), jFrame::dispose);
  }

  /** @param jDialog */
  public static void closes(JDialog jDialog) {
    of(jDialog.getRootPane(), jDialog::dispose);
  }

  private static void of(JComponent rootPane, Runnable runnable) {
    KeyStroke ctrlW = KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK);
    String actionMapKey = "closeWindow";
    rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ctrlW, actionMapKey);
    rootPane.getActionMap().put(actionMapKey, new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        runnable.run();
      }
    });
  }
}
