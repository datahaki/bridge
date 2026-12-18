// code by jph
package ch.alpine.bridge.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ConsoleLoggerTest {
  @ParameterizedTest
  @EnumSource
  void test(ConsoleLogger consoleLogger) {
    consoleLogger.println("text");
  }

  @Test
  void testWrap() {
    try {
      ConsoleLogger.wrap(s -> {
        assertEquals(s.length(), 4);
        throw new RuntimeException();
      }, "text");
      fail();
    } catch (Exception e) {
    }
  }
}
