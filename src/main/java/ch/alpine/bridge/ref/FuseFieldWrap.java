// code by jph
package ch.alpine.bridge.ref;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;

import ch.alpine.bridge.util.Fuse;

class FuseFieldWrap extends BaseFieldWrap {
  public FuseFieldWrap(Field field) {
    super(field);
  }

  @Override // from FieldWrap
  public Object toValue(String string) {
    Boolean value = BooleanParser.orNull(string);
    return Objects.isNull(value) //
        ? null
        : new Fuse(value);
  }

  @Override
  public List<Object> options(Object object) {
    return List.of( //
        new Fuse(false), //
        new Fuse(true));
  }

  @Override // from FieldWrap
  public FieldPanel createFieldPanel(Object object, Object value) {
    return new FuseButton(this, getField().getName());
  }
}
