// code by jph
package ch.alpine.bridge.demo.ref;

import java.awt.Window;
import java.util.function.Supplier;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import ch.alpine.bridge.pro.WindowProvider;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.data.GuiExtension;
import ch.alpine.bridge.ref.util.PanelFieldsEditor;
import ch.alpine.bridge.swing.CheckBoxIcon;

class PanelFieldsEditorDemo implements WindowProvider {
  JTabbedPane create(Supplier<Object> supplier) {
    JTabbedPane jTabbedPane = new JTabbedPane();
    jTabbedPane.addTab("nested", PanelFieldsEditor.nested(supplier.get()).createJScrollPane());
    jTabbedPane.addTab("splits", PanelFieldsEditor.splits(supplier.get()).createJScrollPane());
    jTabbedPane.addTab("single", PanelFieldsEditor.single(supplier.get()).createJScrollPane());
    return jTabbedPane;
  }

  @Override
  public Window getWindow() {
    JFrame jFrame = new JFrame();
    JTabbedPane jTabbedPane = new JTabbedPane();
    jTabbedPane.addTab("guiDev", create(GuiDevel::new));
    jTabbedPane.addTab("guiExt", create(GuiExtension::new));
    jFrame.setContentPane(jTabbedPane);
    return jFrame;
  }

  static void main() {
    // FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    // FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.MONOSPACED, Font.BOLD, 22);
    // ---
    // FieldsEditorParam.GLOBAL.labelFont_override = true;
    // FieldsEditorParam.GLOBAL.labelFont = new Font(Font.SERIF, Font.PLAIN, 13);
    // ---
    FieldsEditorParam.GLOBAL.checkBoxParam.override = true;
    FieldsEditorParam.GLOBAL.checkBoxParam.icon = CheckBoxIcon.LEDGREEN;
    FieldsEditorParam.GLOBAL.checkBoxParam.size = 32;
    // ---
    new PanelFieldsEditorDemo().runStandalone();
  }
}
