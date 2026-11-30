// code by jph
package ch.alpine.bridge.ref.data;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;

@ReflectionMarker
public class MissingTransient {
  /** keyword transient is missing here */
  public Fuse fuse = Fuse.init();
}
