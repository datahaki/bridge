// code by jph
package ch.alpine.bridge.ref.data;

import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.ref.ann.FieldLabel;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.num.Pi;

@ReflectionMarker
public class SimpleLaram {
  @FieldLabel("Nested %a")
  public final List<NestedParam> nestedParams = Arrays.asList( //
      new NestedParam(), //
      new NestedParam());

  @ReflectionMarker
  public static class NestedParam extends BaseParam {
    public transient Fuse some = new Fuse(true);
    public Scalar scalar = Pi.VALUE;
    public String text = "grolley";
  }
}
