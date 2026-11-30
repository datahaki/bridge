// code by jph
package ch.alpine.bridge.ref.util;

import java.util.Set;

import ch.alpine.bridge.util.Fuse;

enum StaticHelper {
  ;
  static final Set<Class<?>> COMPACT = Set.of(Fuse.class, Boolean.class);
}
