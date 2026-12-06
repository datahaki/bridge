// code by jph
package ch.alpine.bridge.awt;

import java.awt.Rectangle;
import java.awt.Window;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;

/** loads and saves window position
 * 
 * uses reflection for storage and recovery
 * 
 * @see ObjectProperties */
@ReflectionMarker
public class WindowBoundsNested {
  private static final int OFFSET = 100;
  private static final int SIZE = 800;
  /** function is typically called before the given window is made visible
   * 
   * loads previous window bounds from file, and attaches listeners to
   * track the window positioning and resizing. when the window is closed,
   * the last bounds are stored in the given file.
   * 
   * @param window
   * @param path */
  public Rectangle rectangle = new Rectangle(OFFSET, OFFSET, SIZE, SIZE);

  public void persistent(Window window) {
    // IO.println("ALL VIS "+getBoundsAllVisible());
    // IO.println("LOAD "+rectangle);
    rectangle = ScreenRectangles.create().allVisible(rectangle);
    // IO.println("ALLV "+boundsAllVisible);
    window.setBounds(rectangle);
    // IO.println("BNDS="+window.getBounds());
    // TODO for JFrame to extendedState
    WindowClosed.runs(window, () -> rectangle = window.getBounds());
    /* this component listener is only needed to establish "shift"
     * therefore the listener is removed upon the first invocation
     * of componentMoved */
  }
}
