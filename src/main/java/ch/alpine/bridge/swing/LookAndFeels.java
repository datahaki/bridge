// code by gjoel, jph, gemini
package ch.alpine.bridge.swing;

import java.awt.Window;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatIntelliJLaf;
import com.formdev.flatlaf.FlatLightLaf;

import ch.alpine.bridge.os.OperatingSystem;
import ch.alpine.tensor.ext.PackageTestAccess;

/** Do not invoke LookAndFeel#getDefaults()
 * but modify keys only via UIManager.getDefaults().
 * 
 * as of April 2022, this function should be called
 * once before any GUI is initialized.
 * 
 * changing the layout while GUI elements are already visible
 * will result in exceptions thrown, and possibly the
 * program not terminating at all! */
public enum LookAndFeels {
  DEFAULT(MetalLookAndFeel::new),
  DARK(FlatDarkLaf::new),
  LIGHT(FlatLightLaf::new),
  // Note: Motif L&F does not support LookAndFeel#getDefaults() on all setups.
  CDE_MOTIF(() -> "com.sun.java.swing.plaf.motif.MotifLookAndFeel"),
  DRACULA(FlatDarculaLaf::new),
  INTELLI_J(FlatIntelliJLaf::new),
  NIMBUS(NimbusLookAndFeel::new),
  GTK_PLUS(() -> "com.sun.java.swing.plaf.gtk.GTKLookAndFeel");

  private final Supplier<Object> supplier;

  LookAndFeels(Supplier<Object> supplier) {
    this.supplier = supplier;
  }

  public void updateComponentTreeUI() {
    if (SwingUtilities.isEventDispatchThread())
      apply();
    else
      try {
        SwingUtilities.invokeAndWait(this::apply);
      } catch (Exception exception) {
        throw new RuntimeException(exception);
      }
  }

  private void apply() {
    try {
      Object object = supplier.get();
      if (object instanceof LookAndFeel lookAndFeel)
        UIManager.setLookAndFeel(lookAndFeel);
      else
        UIManager.setLookAndFeel(object.toString());
      for (Window window : Window.getWindows())
        SwingUtilities.updateComponentTreeUI(window);
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  public static void autoDetect() {
    OperatingSystem.get().lookAndFeels().updateComponentTreeUI();
  }

  @PackageTestAccess
  static List<LookAndFeels> standard() {
    return List.of(DEFAULT, DARK, LIGHT, CDE_MOTIF, DRACULA, INTELLI_J);
  }
}
