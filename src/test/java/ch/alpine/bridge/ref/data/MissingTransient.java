// code by jph
package ch.alpine.bridge.ref.data;

import ch.alpine.bridge.ref.Fuse;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public class MissingTransient {
  /** keyword transient is missing here */
  public Fuse fuse = Fuse.init();
}
