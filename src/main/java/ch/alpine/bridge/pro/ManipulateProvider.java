// code by jph
package ch.alpine.bridge.pro;

import java.awt.Container;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import ch.alpine.bridge.awt.CtrlW;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.io.ProcessLeaseGuard;
import ch.alpine.bridge.io.ProcessLeaseGuard.Lease;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.PanelFieldsEditor;
import ch.alpine.bridge.swing.LookAndFeels;

/** implementing classes are subject to introspection
 * 
 * @see PanelFieldsEditor
 * @see ReflectionMarker */
public non-sealed interface ManipulateProvider extends RunProvider {
  /** @return container that is shown right to the parameter configuration
   * side pane non null */
  Container getContainer();

  /** non-blocking
   * 
   * @return jFrame, or null
   * @apiNote should not be used for testing */
  @Override
  default JFrame runStandalone() {
    ImageIO.setUseCache(false);
    ProcessLeaseGuard processLeaseGuard = new ProcessLeaseGuard(getClass().getName());
    Optional<Lease> optional = processLeaseGuard.tryAcquire();
    if (optional.isPresent()) {
      Lease lease = optional.orElseThrow();
      ResourceLocator resourceLocator = ResourceLocator.of(getClass());
      resourceLocator.tryLoad(this); // assign field values from properties file
      JFrame jFrame = Manipulate.asFrame(this, this::getContainer);
      jFrame.setTitle(FriendlyFormat.defaultTitle(getClass()));
      WindowClosed.runs(jFrame, this::windowClosed); // custom ops
      WindowClosed.runs(jFrame, () -> resourceLocator.trySave(this)); // store field values
      WindowClosed.runs(jFrame, lease::close);
      SwingUtilities.invokeLater(() -> {
        LookAndFeels.autoDetect();
        CtrlW.closes(jFrame); // has to come after laf auto detect
        // boolean fullscreen = false;
        // if (isFullScreen()) {
        // GraphicsDevice graphicsDevice = //
        // GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        // if (graphicsDevice.isFullScreenSupported()) {
        // graphicsDevice.setFullScreenWindow(jFrame);
        // fullscreen = true;
        // }
        // // WindowClosed.runs(jFrame, () -> {
        // // if (graphicsDevice.getFullScreenWindow() == jFrame)
        // // graphicsDevice.setFullScreenWindow(null);
        // // });
        // }
        // if (!fullscreen)
        jFrame.setVisible(true);
      });
      return jFrame;
    }
    return null;
  }

  /** @return */
  default JFrame runWithin() {
    ResourceLocator resourceLocator = ResourceLocator.of(getClass());
    resourceLocator.tryLoad(this); // assign field values from properties file
    JFrame jFrame = Manipulate.asFrame(this, this::getContainer);
    jFrame.setTitle(FriendlyFormat.defaultTitle(getClass()));
    WindowClosed.runs(jFrame, this::windowClosed); // custom ops
    WindowClosed.runs(jFrame, () -> resourceLocator.trySave(this)); // store field values
    SwingUtilities.invokeLater(() -> {
      CtrlW.closes(jFrame);
      jFrame.setVisible(true);
    });
    return jFrame;
  }
  // default boolean isFullScreen() {
  // return false;
  // }

  /** invoked when window closes, allows app to perform clean up
   * e.g. thread stop */
  default void windowClosed() {
  }
}
