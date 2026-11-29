// code by jph
package ch.alpine.bridge.ref;

import java.lang.reflect.Field;
import java.util.List;

class BooleanFieldWrap extends BaseFieldWrap {
  public BooleanFieldWrap(Field field) {
    super(field);
  }

  @Override // from FieldWrap
  public Object toValue(String string) {
    return BooleanParser.orNull(string);
  }

  @Override
  public List<Object> options(Object object) {
    return List.of( //
        Boolean.FALSE, //
        Boolean.TRUE);
  }

  @Override // from FieldWrap
  public FieldPanel createFieldPanel(Object object, Object value) {
    return new BooleanCheckBox(this, (Boolean) value);
  }

  @Override
  public FieldPanel createFieldPanelToolbar(Object object, Object value, String text) {
    return new TogglePanel(this, text, (Boolean) value);
  }
}
