// code by jph
package ch.alpine.bridge.io;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HtmlUtf8Test {
  @TempDir
  Path tempDir;

  @Test
  void testSimple() throws IOException {
    Path path = tempDir.resolve("page.html");
    assertFalse(Files.exists(path));
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(path)) {
      htmlUtf8.appendln("some");
    }
    assertTrue(Files.exists(path));
  }

  @Test
  void testIndex() {
    Path path = tempDir.resolve("index.html");
    assertFalse(Files.exists(path));
    HtmlUtf8.index(path, "title", "cols", "fl", "vl", "fr", "vr");
    assertTrue(Files.exists(path));
  }
}
