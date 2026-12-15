// code by gemini
package ch.alpine.bridge.ref;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.swing.filechooser.FileFilter;

import ch.alpine.bridge.ref.ann.FieldExistingDirectory;
import ch.alpine.bridge.ref.ann.FieldExistingFile;
import ch.alpine.bridge.ref.ann.FieldFileExtension;
import ch.alpine.bridge.ref.ann.FieldFileExtensions;

class PathFieldWrap extends BaseFieldWrap {
  private final FieldExistingDirectory fieldExistingDirectory;
  private final FieldExistingFile fieldExistingFile;
  private final List<FileFilter> fileFilters;

  public PathFieldWrap(Field field) {
    super(field);
    fieldExistingDirectory = field.getAnnotation(FieldExistingDirectory.class);
    fieldExistingFile = field.getAnnotation(FieldExistingFile.class);
    fileFilters = Arrays.stream(field.getAnnotationsByType(FieldFileExtension.class)) //
        .map(FieldFileExtensions::of) //
        .toList();
  }

  @Override // from FieldWrap
  public Object toValue(String string) {
    return Path.of(string);
  }

  @Override // from FieldWrap
  public boolean isValidValue(Object value) {
    Path path = (Path) value;
    if (Objects.nonNull(fieldExistingDirectory) && !Files.isDirectory(path))
      return false;
    if (Objects.nonNull(fieldExistingFile) && !Files.isRegularFile(path))
      return false;
    return fileFilters.isEmpty() || fileFilters.stream().anyMatch(filter -> filter.accept(path.toFile()));
  }

  @Override // from FieldWrap
  public List<Object> options(Object object) {
    return List.of();
  }

  @Override // from FieldWrap
  public FieldPanel createFieldPanel(Object object, Object value) {
    return new PathPanel(this, (Path) value, fileFilters);
  }
}
