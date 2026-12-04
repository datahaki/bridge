// code by jph
package ch.alpine.bridge.pro;

public sealed interface RunProvider permits //
    ManipulateProvider, //
    WindowProvider, //
    VoidProvider {
  /** @return */
  Object runStandalone();
}
