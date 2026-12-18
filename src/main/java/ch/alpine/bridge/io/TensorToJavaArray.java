// code by jph
package ch.alpine.bridge.io;

import java.util.List;
import java.util.stream.Stream;

import ch.alpine.extern.Int;
import ch.alpine.tensor.Tensor;

public enum TensorToJavaArray {
  ;
  private static final String TERM = " //";

  public static List<String> matrix(String string, Tensor matrix) {
    Int myI = new Int();
    int end = matrix.length() - 1;
    return Stream.concat( //
        Stream.of("static final double[][] " + string + " = {" + TERM), //
        matrix.stream() //
            .map(Object::toString) //
            .map(e -> e + (myI.getAndIncrement() == end ? "};" : "," + TERM)))
        .toList();
  }
}
