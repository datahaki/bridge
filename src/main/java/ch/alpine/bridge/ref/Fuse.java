// code by jph
package ch.alpine.bridge.ref;

import java.io.Serializable;

/** best used with the modifier transient */
public class Fuse implements Serializable {
  public static Fuse init() {
    return new Fuse(false);
  }

  private volatile boolean value = false;

  public Fuse(boolean value) {
    this.value = value;
  }

  public boolean getAndClear() {
    boolean prevState = value;
    value = false;
    return prevState;
  }

  public void trigger() {
    value = true;
  }

  @Override
  public String toString() {
    return Boolean.toString(value);
  }
}
