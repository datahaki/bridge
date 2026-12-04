// code by jph, gemini
package ch.alpine.bridge.awt;

import java.awt.Component;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LazyMouse extends MouseAdapter {
  public static final float TOLERANCE_DEFAULT = 3f;
  private Point pressedScreen = new Point();
  private boolean withinTolerance;
  private float tolerance = TOLERANCE_DEFAULT;
  private final LazyMouseListener listener;

  public LazyMouse(LazyMouseListener listener) {
    this.listener = listener;
  }

  public void setTolerance(float tolerance) {
    if (tolerance < 0f) {
      throw new IllegalArgumentException("tolerance is negative");
    }
    this.tolerance = tolerance;
  }

  @Override
  public void mousePressed(MouseEvent e) {
    pressedScreen = e.getLocationOnScreen();
    withinTolerance = true;
  }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (withinTolerance && !isWithinTolerance(e.getLocationOnScreen())) {
      withinTolerance = false;
    }
    if (!withinTolerance) {
      listener.lazyDragged(e);
    }
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    if (withinTolerance && isWithinTolerance(e.getLocationOnScreen())) {
      listener.lazyClicked(e);
    }
    withinTolerance = false;
  }

  private boolean isWithinTolerance(Point currentScreen) {
    return Math.hypot(currentScreen.x - pressedScreen.x, currentScreen.y - pressedScreen.y) <= tolerance;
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
