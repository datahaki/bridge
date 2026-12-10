// code by jph
package ch.alpine.bridge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FuseTest {
  @Test
  void test() {
    Fuse fuse = Fuse.init();
    assertFalse(fuse.getAndClear());
    fuse.trigger();
    assertTrue(fuse.getAndClear());
    assertFalse(fuse.getAndClear());
    assertEquals(fuse, Fuse.init());
    assertNotEquals(fuse, 3.14);
  }
}
