// code by jph
package ch.alpine.bridge.gfx;

import java.awt.geom.Point2D;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.mat.MatrixQ;

public enum IdentityFrame2D implements Frame2D {
  INSTANCE;

  @Override
  public Point2D toPoint2D(Tensor xy) {
    VectorQ.requireLength(xy, 2);
    return new Point2D.Double( //
        xy.Get(0).number().doubleValue(), //
        xy.Get(1).number().doubleValue());
  }

  @Override
  public Tensor toVector(Tensor xy) {
    VectorQ.requireLength(xy, 2);
    return xy;
  }

  @Override
  public Point2D originToPoint2D() {
    return new Point2D.Double(0.0, 0.0);
  }

  @Override
  public Frame2D dot(Tensor matrix) {
    MatrixQ.requireSize(matrix, 3, 3);
    return new AffineFrame2D(matrix);
  }

  @Override
  public Tensor toModel(int x, int y) {
    return Tensors.vector(x, y);
  }

  @Override
  public Scalar det() {
    return RealScalar.ONE;
  }

  @Override
  public Scalar sqrtDet() {
    return RealScalar.ONE;
  }

  @Override
  public Tensor matrix_copy() {
    return IdentityMatrix.of(3);
  }

  @Override
  public boolean isAxisAligned() {
    return true;
  }

  @Override
  public String toString() {
    return MathematicaFormat.concise("Frame2D", "Id");
  }
}
