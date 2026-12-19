// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Optional;

import ch.alpine.bridge.fig.BaseShowable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.gfx.GeometricLayer;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.lie.rot.Cross;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.CoordinateBounds;
import ch.alpine.tensor.sca.N;

public class ArrowPlot extends BaseShowable {
  // TODO the use of GeometricLayer with Id[3] is unfortunate
  private static final GeometricLayer GEOMETRIC_LAYER = //
      new GeometricLayer(IdentityMatrix.of(3).maps(N.DOUBLE));
  // ---
  private final Path2D.Double path = new Path2D.Double();
  private final Tensor src;
  private final Tensor dst;

  public ArrowPlot(Tensor p0, Tensor p1) {
    this.src = p0;
    this.dst = p1;
  }

  @Override
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    graphics.setColor(getColor());
    Point2D p1 = showableConfig.model2point(src);
    Point2D p2 = showableConfig.model2point(dst);
    double distance = p1.distance(p2);
    if (1 < distance) {
      Tensor t1 = Tensors.vector(p1.getX(), p1.getY());
      Tensor t2 = Tensors.vector(p2.getX(), p2.getY());
      Tensor dir = t2.subtract(t1).multiply(RealScalar.of(1.0 / distance));
      Tensor ort = Cross.of(dir);
      Tensor polygon = Tensors.of(t2.add(ort), t1, t2.subtract(ort));
      path.reset();
      GEOMETRIC_LAYER.toPath2D(path, polygon);
      graphics.fill(path);
    }
  }

  @Override
  public Optional<CoordinateBoundingBox> fullPlotRange() {
    return Optional.of(CoordinateBounds.of(Tensors.of(src, dst)));
  }
}
