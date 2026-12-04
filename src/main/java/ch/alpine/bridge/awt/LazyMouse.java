// code by jph, gemini
package ch.alpine.bridge.awt;

import java.awt.Component;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

public class LazyMouse extends MouseAdapter {
  public static final float TOLERANCE_DEFAULT = 3f;
  // ---
  private final LazyMouseListener lazyMouseListener;
  // ---
  private float tolerance = TOLERANCE_DEFAULT;
  private Point pressedScreen = new Point();
  private boolean withinTolerance = false;

  public LazyMouse(LazyMouseListener lazyMouseListener) {
    this.lazyMouseListener = Objects.requireNonNull(lazyMouseListener);
  }

  public void setTolerance(float tolerance) {
    if (tolerance < 0f)
      throw new IllegalArgumentException("tolerance is negative");
    this.tolerance = tolerance;
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    pressedScreen = mouseEvent.getLocationOnScreen();
    withinTolerance = true;
  }

  @Override
  public void mouseDragged(MouseEvent mouseEvent) {
    if (withinTolerance && !isWithinTolerance(mouseEvent.getLocationOnScreen()))
      withinTolerance = false;
    if (!withinTolerance)
      lazyMouseListener.lazyDragged(mouseEvent);
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    if (withinTolerance && isWithinTolerance(mouseEvent.getLocationOnScreen()))
      lazyMouseListener.lazyClicked(mouseEvent);
    withinTolerance = false;
  }

  private boolean isWithinTolerance(Point currentScreen) {
    return Math.hypot( //
        currentScreen.x - pressedScreen.x, //
        currentScreen.y - pressedScreen.y) <= tolerance;
  }

  public void attachTo(Component component) {
    component.addMouseListener(this);
    component.addMouseMotionListener(this);
  }

  public void detachFrom(Component component) {
    component.removeMouseListener(this);
    component.removeMouseMotionListener(this);
  }
}
