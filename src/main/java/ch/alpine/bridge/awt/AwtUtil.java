// code by jph
package ch.alpine.bridge.awt;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JToolBar;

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

  /** @param icon
   * @return possibly animated icon as JLabel */
  public static JLabel iconAsLabel(Icon icon) {
    return new FitIconLabel(icon);
  }

  public static void addSeparator(JToolBar jToolBar) {
    // some look and feels introduce a vertical line | as separator...
    // jToolBar.addSeparator();
    // jToolBar.add(new JLabel("\u2000"));
    jToolBar.add(new JLabel("\u2000"));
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

  /** @param dur_tpp
   * @param width
   * @param height
   * @return dimension that does not exceed width x height */
  public static Dimension aspect(Scalar dur_tpp, int width, int height) {
    Scalar factor = Sqrt.FUNCTION.apply( //
        dur_tpp.divide(RealScalar.of(Math.multiplyExact(width, height))));
    if (Scalars.lessThan(RealScalar.ONE, factor))
      factor = RealScalar.ONE;
    return new Dimension( //
        Round.intValueExact(factor.multiply(RealScalar.of(width))), //
        Round.intValueExact(factor.multiply(RealScalar.of(height))));
  }

  public static Point2D center(Rectangle rectangle) {
    return new Point2D.Double( //
        rectangle.getCenterX(), //
        rectangle.getCenterY());
  }
}
