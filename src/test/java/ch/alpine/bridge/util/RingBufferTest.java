// code by jph
package ch.alpine.bridge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RingBufferTest {
  @Test
  void test() {
    RingBuffer<String> ringBuffer = new RingBuffer<>(5);
    assertEquals(ringBuffer.capacity(), 5);
    assertTrue(ringBuffer.isEmpty());
    for (int i = 0; i < 17; ++i)
      ringBuffer.append("" + i);
    assertEquals(ringBuffer.size(), 5);
    assertEquals(ringBuffer.toString(), "[15, 16, 12, 13, 14]");
    assertEquals(ringBuffer.get(0), "" + 15);
    assertEquals(ringBuffer.get(1), "" + 16);
    assertEquals(ringBuffer.get(2), "" + 12);
    assertEquals(ringBuffer.get(3), "" + 13);
    assertEquals(ringBuffer.get(4), "" + 14);
  }

  @Test
  void testZero() {
    RingBuffer<String> ringBuffer = new RingBuffer<>(0);
    assertEquals(ringBuffer.capacity(), 0);
    assertThrows(Exception.class, () -> ringBuffer.append(""));
  }

  @Test
  void testNegative() {
    assertThrows(Exception.class, () -> new RingBuffer<>(-1));
  }
}
