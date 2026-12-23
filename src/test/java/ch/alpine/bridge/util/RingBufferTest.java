// code by jph
package ch.alpine.bridge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RingBufferTest {
  @Test
  void test() {
    RingBuffer<String> ringBuffer = new RingBuffer<>(5);
    assertTrue(ringBuffer.isEmpty());
    for (int i = 0; i < 17; ++i)
      ringBuffer.append("" + i);
    assertEquals(ringBuffer.size(), 5);
    assertEquals(ringBuffer.toString(), "[15, 16, 12, 13, 14]");
  }
}
