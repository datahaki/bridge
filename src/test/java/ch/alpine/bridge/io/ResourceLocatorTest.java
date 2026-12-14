// code by jph
package ch.alpine.bridge.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class ResourceLocatorTest {
  @TempDir
  Path tempDir;

  @Test
  void test() {
    ResourceLocator resourceLocator = new ResourceLocator(tempDir);
    assertEquals(resourceLocator.resolve(""), tempDir);
    Path path = resourceLocator.properties(getClass());
    assertFalse(Files.isRegularFile(path));
    resourceLocator.tryLoad(new ResourceLocatorTest());
    resourceLocator.trySave(new ResourceLocatorTest());
    ResourceLocator rl2 = resourceLocator.sub("here");
    Path node = tempDir.resolve("here");
    assertTrue(Files.isDirectory(node));
    assertEquals(rl2.resolve(""), node);
  }

  @Test
  void testNull() {
    assertThrows(Exception.class, () -> new ResourceLocator(null));
  }
}
