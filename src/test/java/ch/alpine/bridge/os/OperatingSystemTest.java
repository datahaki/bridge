// code by jph
package ch.alpine.bridge.os;

import org.junit.jupiter.api.Test;

import ch.alpine.bridge.io.ConsoleLogger;

class OperatingSystemTest {
  @Test
  void test() {
    OperatingSystem operatingSystem = OperatingSystem.get();
    ConsoleLogger.INFO.println(operatingSystem);
    operatingSystem.lookAndFeels();
  }
}
