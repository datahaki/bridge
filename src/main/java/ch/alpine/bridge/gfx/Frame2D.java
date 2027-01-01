// code by jph
package ch.alpine.bridge.gfx;

import java.awt.geom.Point2D;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;

public interface Frame2D {
  Point2D toPoint2D(Tensor xy);

  Tensor toVector(Tensor xy);

  Point2D originToPoint2D();

  Frame2D dot(Tensor matrix);

  Tensor toModel(int x, int y);

  Scalar det();

  Scalar sqrtDet();

  Tensor matrix_copy();

  boolean isAxisAligned();
}
