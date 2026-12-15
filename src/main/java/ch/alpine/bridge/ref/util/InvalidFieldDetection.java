// code by jph
package ch.alpine.bridge.ref.util;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import ch.alpine.bridge.ref.FieldWrap;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldExistingDirectory;
import ch.alpine.bridge.ref.ann.FieldExistingFile;
import ch.alpine.bridge.ref.ann.FieldFileExtension;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Clip;

/** Remark:
 * field with the modifier `transient` are excluded from inspection */
public class InvalidFieldDetection extends ObjectFieldIo {
  /** @param object
   * @return */
  public static List<FieldValueRecord> of(Object object) {
    InvalidFieldDetection invalidFieldCollection = new InvalidFieldDetection();
    ObjectFields.of(object, invalidFieldCollection);
    return invalidFieldCollection.list();
  }

  /** @param object
   * @return */
  public static boolean isEmpty(Object object) {
    return of(object).isEmpty();
  }

  // ---
  private final List<FieldValueRecord> list = new LinkedList<>();

  /** @param field
   * @param annotationClass
   * @param cls
   * @return whether annotationClass can be combined with field */
  private static <T extends Annotation> boolean require(Field field, Class<T> annotationClass, Class<?>... cls) {
    Class<?> class_field = field.getType();
    T annotation = field.getAnnotation(annotationClass);
    return Objects.isNull(annotation) //
        || Set.of(cls).contains(class_field);
  }

  @Override // from ObjectFieldVisitor
  public void accept(String key, FieldWrap fieldWrap, Object object, Object value) {
    Field field = fieldWrap.getField();
    boolean valid = true;
    {
      valid &= require(field, FieldClip.class, Scalar.class, Clip.class, Integer.class);
      valid &= require(field, FieldSlider.class, Scalar.class, Clip.class, Integer.class);
      valid &= require(field, FieldExistingDirectory.class, Path.class, File.class);
      valid &= require(field, FieldExistingFile.class, Path.class, File.class);
      valid &= require(field, FieldFileExtension.class, Path.class, File.class);
    }
    {
      if (field.getType().equals(Fuse.class))
        valid &= Modifier.isTransient(field.getModifiers());
    }
    try {
      fieldWrap.options(object);
    } catch (Exception exception) {
      valid = false;
    }
    {
      FieldSelectionArray fieldSelectionArray = field.getAnnotation(FieldSelectionArray.class);
      if (Objects.nonNull(fieldSelectionArray))
        valid &= Arrays.stream(fieldSelectionArray.value()) //
            .map(fieldWrap::toValue) //
            .allMatch(Objects::nonNull);
    }
    {
      FieldSelectionCallback fieldSelectionCallback = field.getAnnotation(FieldSelectionCallback.class);
      if (Objects.nonNull(fieldSelectionCallback))
        try {
          Method method = object.getClass().getMethod(fieldSelectionCallback.value());
          method.trySetAccessible();
          if (!method.isAnnotationPresent(ReflectionMarker.class)) {
            System.err.println("not annotated: " + method);
            valid = false;
          }
          valid &= method.invoke(object) instanceof List<?> list //
              && list.stream().allMatch(Objects::nonNull);
        } catch (Exception exception) {
          System.err.println("method crash: " + fieldSelectionCallback.value());
          valid = false;
        }
    }
    if (!field.getType().equals(File.class)) {
      try {
        valid &= Objects.nonNull(value) && fieldWrap.isValidValue(value);
      } catch (Exception exception) {
        valid = false;
      }
    }
    if (!valid)
      list.add(new FieldValueRecord(key, fieldWrap, object, value));
  }

  public List<FieldValueRecord> list() {
    return list;
  }
}
