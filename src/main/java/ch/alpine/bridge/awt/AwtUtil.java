// code by jph
package ch.alpine.bridge.awt;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;

import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JRootPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.sca.Round;
import ch.alpine.tensor.sca.pow.Sqrt;

/** Abstract Window Toolkit Utilities */
public enum AwtUtil {
  ;
  public static Point center(Dimension dimension) {
    return new Point(dimension.width / 2, dimension.height / 2);
  }

  public static JLabel iconAsLabel(Icon icon) {
    return new FitIconLabel(icon);
  }

  public static void addSeparator(JToolBar jToolBar) {
    // some look and feels introduce a vertical line | as separator...
    // jToolBar.addSeparator();
    // jToolBar.add(new JLabel("\u2000"));
    jToolBar.add(new JLabel("\u2000"));
  }

  /** @param jFrame */
  public static void ctrlW(JFrame jFrame) {
    ctrlW(jFrame.getRootPane(), jFrame::dispose);
  }

  /** @param jDialog */
  public static void ctrlW(JDialog jDialog) {
    ctrlW(jDialog.getRootPane(), jDialog::dispose);
  }

  private static void ctrlW(JRootPane rootPane, Runnable runnable) {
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

  /** @param resolution
   * @param dimension
   * @return */
  public static Dimension aspect(int resolution, int width, int height) {
    Scalar factor = Sqrt.FUNCTION.apply(Rational.of( //
        resolution, width).multiply(Rational.of(resolution, height)));
    if (Scalars.lessThan(RealScalar.ONE, factor))
      factor = RealScalar.ONE;
    return new Dimension( //
        Round.intValueExact(factor.multiply(RealScalar.of(width))), //
        Round.intValueExact(factor.multiply(RealScalar.of(height))));
  }

  public static Dimension aspect(Scalar dur_tpp, int width, int height) {
    Scalar factor = Sqrt.FUNCTION.apply( //
        dur_tpp.divide(RealScalar.of(Math.multiplyExact(width, height))));
    if (Scalars.lessThan(RealScalar.ONE, factor))
      factor = RealScalar.ONE;
    return new Dimension( //
        Round.intValueExact(factor.multiply(RealScalar.of(width))), //
        Round.intValueExact(factor.multiply(RealScalar.of(height))));
  }

  public static Point2D center(Graphics graphics, String string, Point2D point2d) {
    FontMetrics fontMetrics = graphics.getFontMetrics();
    double delta_y = (fontMetrics.getAscent() - fontMetrics.getDescent()) * 0.5;
    double width_half = fontMetrics.stringWidth(string) * 0.5;
    return new Point2D.Double( //
        point2d.getX() - width_half, //
        point2d.getY() + delta_y);
  }

  public static Point2D center(Rectangle rectangle) {
    return new Point2D.Double( //
        rectangle.getCenterX(), //
        rectangle.getCenterY());
  }
}
