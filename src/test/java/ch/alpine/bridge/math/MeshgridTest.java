// code by jph
package ch.alpine.bridge.math;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.extern.Int;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Round;

class MeshgridTest {
  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void testSimple(boolean parallel) {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.absolute(2), Clips.absolute(3));
    Tensor tensor = Meshgrid.of(cbb, 20).image(parallel, t -> t);
    List<Integer> list = Dimensions.of(tensor);
    assertEquals(list, List.of(20, 20, 2));
  }

  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void testRect(boolean parallel) {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.positive(20), Clips.positive(30));
    Meshgrid meshgrid = new Meshgrid(cbb, 2, 4);
    assertEquals(meshgrid.px_incr(), Tensors.vector(5, 15));
    assertEquals(meshgrid.py_decr(), Tensors.vector(26.25, 18.75, 11.25, 3.75));
    Tensor imx = meshgrid.image(parallel, (x, _) -> x).maps(Round.FUNCTION);
    List<Integer> list = Dimensions.of(imx);
    assertEquals(list, List.of(4, 2));
  }

  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void testDim(boolean parallel) {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.positive(20), Clips.positive(30));
    Meshgrid meshgrid = Meshgrid.of(cbb, new Dimension(2, 4));
    assertEquals(meshgrid.px_incr(), Tensors.vector(5, 15));
    assertEquals(meshgrid.py_decr(), Tensors.vector(26.25, 18.75, 11.25, 3.75));
    Tensor imx = meshgrid.image(parallel, (x, _) -> x).maps(Round.FUNCTION);
    List<Integer> list = Dimensions.of(imx);
    assertEquals(list, List.of(4, 2));
  }

  @Test
  void testTmage() {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.absolute(20), Clips.absolute(30));
    Meshgrid meshgrid = Meshgrid.of(cbb, new Dimension(10, 14));
    Int myI = new Int();
    BufferedImage bufferedImage = meshgrid.image((_, _) -> myI.getAndIncrement());
    assertEquals(bufferedImage.getWidth(), 10);
    assertEquals(bufferedImage.getHeight(), 14);
  }
}
