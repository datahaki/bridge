// code by jph
package ch.alpine.bridge.gfx;

import java.awt.geom.Point2D;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;

public interface Frame2D {
  /** only the first 2 entries of x are taken into account
   * 
   * @param vector of the form {px, py, ...}
   * @return */
  Point2D toPoint2D(Tensor xy);

  /** @param px
   * @param py
   * @return vector of length 2 */
  Tensor toVector(Tensor xy);

  /** @return toPoint2D(0, 0) */
  Point2D originToPoint2D();

  /** @param matrix with dimensions 3 x 3
   * @return combined transformation of this and given matrix */
  Frame2D dot(Tensor matrix);

  Tensor toModel(int x, int y);

  /** @return determinant of affine transform, for a standard,
   * right-hand coordinate system, the determinant is negative
   * because pixel coordinates are left handed */
  Scalar det();

  Scalar sqrtDet();

  /** @return 3 x 3 matrix that represents this transformation */
  Tensor matrix_copy();

  /** @return true if rotation by 0, 90, 180, 270 */
  boolean isAxisAligned();
}
