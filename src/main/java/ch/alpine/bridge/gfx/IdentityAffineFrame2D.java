package ch.alpine.bridge.gfx;

import java.awt.geom.Point2D;
import java.io.Serializable;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.mat.MatrixQ;

public final class IdentityAffineFrame2D implements Serializable {
  public static final IdentityAffineFrame2D INSTANCE = new IdentityAffineFrame2D();
  private static final Tensor IDENTITY = IdentityMatrix.of(3);

  private IdentityAffineFrame2D() {
  }

  public static IdentityAffineFrame2D requireIdentity(Tensor matrix) {
    MatrixQ.requireSize(matrix, 3, 3);
    if (!matrix.equals(IDENTITY))
      throw new IllegalArgumentException("Matrix is not the 3x3 identity");
    return INSTANCE;
  }

  public Point2D toPoint2D(Tensor xy) {
    VectorQ.requireLength(xy, 2);
    return new Point2D.Double(xy.Get(0).number().doubleValue(), xy.Get(1).number().doubleValue());
  }

  Tensor toVector(Tensor xy) {
    VectorQ.requireLength(xy, 2);
    return xy;
  }

  Point2D originToPoint2D() {
    return new Point2D.Double(0.0, 0.0);
  }

  public AffineFrame2D dot(Tensor matrix) {
    MatrixQ.requireSize(matrix, 3, 3);
    return new AffineFrame2D(matrix);
  }

  public Tensor toModel(int x, int y) {
    return Tensors.vector(x, y);
  }

  public Scalar det() {
    return RealScalar.ONE;
  }

  public Scalar sqrtDet() {
    return RealScalar.ONE;
  }

  public Tensor matrix_copy() {
    return IDENTITY.copy();
  }

  public boolean isAxisAligned() {
    return true;
  }
}