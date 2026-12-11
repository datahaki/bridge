// code by jph
package ch.alpine.bridge.pro;

import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.io.ProcessLeaseGuard;
import ch.alpine.bridge.io.ProcessLeaseGuard.Lease;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.bridge.swing.LookAndFeels;

public non-sealed interface WindowProvider extends RunProvider {
  /** Careful: multiple invocations may return the same instance, or a new window
   * 
   * @return */
  Window getWindow();

  @Override
  default Window runStandalone() {
    ImageIO.setUseCache(false);
    ProcessLeaseGuard processLeaseGuard = new ProcessLeaseGuard(getClass().getName());
    Optional<Lease> optional = processLeaseGuard.tryAcquire();
    if (optional.isPresent()) {
      Lease lease = optional.orElseThrow();
      Window window = getWindow();
      ResourceLocator resourceLocator = ResourceLocator.of(getClass());
      WindowBounds manipulateConfig = resourceLocator.tryLoad(new WindowBounds());
      manipulateConfig.persistent(window);
      window.addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosed(WindowEvent windowEvent) {
          resourceLocator.trySave(manipulateConfig);
        }
      });
      WindowClosed.runs(window, lease::close);
      if (window instanceof JFrame jFrame) {
        jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        if (jFrame.getTitle().isEmpty())
          jFrame.setTitle(FriendlyFormat.defaultTitle(getClass()));
        AwtUtil.ctrlW(jFrame);
      }
      if (window instanceof JDialog jDialog) {
        jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        if (jDialog.getTitle().isEmpty())
          jDialog.setTitle(FriendlyFormat.defaultTitle(getClass()));
        AwtUtil.ctrlW(jDialog);
      }
      SwingUtilities.invokeLater(() -> {
        LookAndFeels.autoDetect();
        window.setVisible(true);
      });
      return window;
    }
    return null;
  }
}
