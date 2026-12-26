// code by jph
package ch.alpine.bridge.math;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.Serializable;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.N;

/** the name is inspired by MATLAB::meshgrid
 * 
 * @param cbb
 * @param width
 * @param height */
public record Meshgrid(CoordinateBoundingBox cbb, int width, int height) implements Serializable {
  public static Meshgrid of(CoordinateBoundingBox cbb, int res) {
    return new Meshgrid(cbb, res, res);
  }

  /** @param cbb
   * @param dimension of the "image" produced by {@link #image(ScalarBinaryOperator)}
   * @return */
  public static Meshgrid of(CoordinateBoundingBox cbb, Dimension dimension) {
    return new Meshgrid(cbb, dimension.width, dimension.height);
  }

  public int pixelCount() {
    return Math.multiplyExact(width, height);
  }

  /** the function is called "image" because of the ordering of the return values:
   * dim 0 has cbb.clip(1) decreasing
   * dim 1 has cbb.clip(0) increasing
   * 
   * @param tuo that maps a vector {x, y} to a tensor
   * @return tensor with {@link Dimensions} height x width */
  public Tensor image(boolean parallel, TensorUnaryOperator tuo) {
    Tensor px = px_incr();
    Tensor py = py_decr();
    Stream<Tensor> stream = py.stream();
    if (parallel)
      stream = stream.parallel();
    return Tensor.of(stream //
        .map(y -> TensorMap.of(x -> tuo.apply(Tensor.wrap(List.of(x, y))), px)), py.length());
  }

  public Tensor image(boolean parallel, BiFunction<Scalar, Scalar, ? extends Tensor> sbo) {
    Tensor px = px_incr();
    Tensor py = py_decr();
    Stream<Tensor> stream = py.stream();
    if (parallel)
      stream = stream.parallel();
    return Tensor.of(stream //
        .map(Scalar.class::cast) //
        .map(y -> TensorMap.vector(x -> sbo.apply(x, y), px)), py.length());
  }

  public BufferedImage image(BiFunction<Scalar, Scalar, Integer> sbo) {
    BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    int[] pixels = ((DataBufferInt) bufferedImage.getRaster().getDataBuffer()).getData();
    Tensor px = px_incr();
    Tensor py = py_decr();
    int c = -1;
    for (int y = 0; y < height; ++y)
      for (int x = 0; x < width; ++x)
        pixels[++c] = sbo.apply(px.Get(x), py.Get(y));
    return bufferedImage;
  }

  /** @return vector of {@link Tensor#length()} width */
  public Tensor px_incr() {
    // TODO N.DOUBLE should be configurable! possibly take precision from cbb?
    return Subdivide.intermediate_increasing(cbb.clip(0), width).maps(N.DOUBLE);
  }

  /** @return vector of {@link Tensor#length()} height */
  public Tensor py_decr() {
    return Subdivide.intermediate_decreasing(cbb.clip(1), height).maps(N.DOUBLE);
  }
}
