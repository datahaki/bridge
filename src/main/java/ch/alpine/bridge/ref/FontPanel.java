// code by jph
package ch.alpine.bridge.ref;

import java.awt.Component;
import java.awt.Font;
import java.util.Objects;

import javax.swing.JComponent;
import javax.swing.JDialog;

import ch.alpine.bridge.swing.DialogBuilder;
import ch.alpine.bridge.swing.FontDialog;

class FontPanel extends DialogPanel {
  private static final Font FALLBACK = new Font(Font.DIALOG, Font.PLAIN, 12);

  public FontPanel(FieldWrap fieldWrap, Font font) {
    super(fieldWrap, font);
    // ---
    JComponent jTextField = getTextFieldComponent();
    jTextField.addMouseWheelListener(mouseWheelEvent -> {
      Object object = fieldWrap.toValue(getText());
      if (Objects.nonNull(object)) {
        Font current = (Font) object;
        float size = current.getSize() + mouseWheelEvent.getWheelRotation();
        current = current.deriveFont(size);
        String string = fieldWrap.toString(current);
        setText(string);
        indicateGui();
        nofifyIfValid(string);
      }
    });
  }

  @Override // from DialogPanel
  protected JDialog createDialog(Component component, Object value) {
    Font fallback = Objects.isNull(value) ? FALLBACK : (Font) value;
    FontDialog fontDialog = new FontDialog(fallback) {
      @Override
      public void selection(Font current) {
        updateAndNotify(current);
      }
    };
    return DialogBuilder.create(component, fontDialog);
  }
}
