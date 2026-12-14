// code by jph
package ch.alpine.bridge.ref.util;

import java.util.Set;

import ch.alpine.bridge.util.Fuse;

enum StaticHelper {
  ;
  /** field editor (e.g. JButton, JCheckBox) contains label
   * and thus omit title label */
  public static final Set<Class<?>> COMPACT = Set.of( //
      Fuse.class, //
      Boolean.class);
}
