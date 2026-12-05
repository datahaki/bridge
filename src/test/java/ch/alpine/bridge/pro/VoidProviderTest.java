// code by jph
package ch.alpine.bridge.pro;

import org.junit.jupiter.api.Test;

class VoidProviderTest implements VoidProvider {
  @Override
  public Void runStandalone() {
    return null;
  }

  @Test
  void test() {
    new VoidProviderTest().runStandalone();
  }
}
