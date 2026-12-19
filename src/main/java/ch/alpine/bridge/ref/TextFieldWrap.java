// code by jph
package ch.alpine.bridge.ref;

import java.lang.reflect.Field;
import java.util.List;

import ch.alpine.bridge.util.Text;

class TextFieldWrap extends BaseFieldWrap {
  public TextFieldWrap(Field field) {
    super(field);
  }

  @Override // from FieldWrap
  public Object toValue(String string) {
    return new Text(string);
  }

  @Override
  public List<Object> options(Object object) {
    return List.of();
  }

  @Override
  public FieldPanel createFieldPanel(Object object, Object value) {
    return new TextPanel(this, value);
  }
}
