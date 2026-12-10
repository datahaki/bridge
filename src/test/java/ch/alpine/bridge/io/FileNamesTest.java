// code by jph
package ch.alpine.bridge.io;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class FileNamesTest {
  @Test
  void test() {
    Path path = Path.of("src", "test", "java").toAbsolutePath();
    long count = FileNames.all(path).count();
    assertTrue(100 < count);
  }
}
