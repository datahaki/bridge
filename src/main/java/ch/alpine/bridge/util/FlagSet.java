// code by jph, gemini
package ch.alpine.bridge.util;

import java.io.Serializable;
import java.util.EnumSet;
import java.util.Set;

/** used to manage a set of boolean options */
public class FlagSet<E extends Enum<E>> implements Serializable {
  public static <E extends Enum<E>> FlagSet<E> allOf(Class<E> enumType) {
    return new FlagSet<>(EnumSet.allOf(enumType));
  }

  public static <E extends Enum<E>> FlagSet<E> noneOf(Class<E> enumType) {
    return new FlagSet<>(EnumSet.noneOf(enumType));
  }

  // ---
  private final Set<E> set;

  private FlagSet(EnumSet<E> set) {
    this.set = set;
  }

  public void set(E element, boolean enabled) {
    if (enabled)
      set.add(element);
    else
      set.remove(element);
  }

  public boolean add(E element) {
    return set.add(element);
  }

  public boolean contains(E element) {
    return set.contains(element);
  }

  public void clear() {
    set.clear();
  }

  @Override
  public String toString() {
    return set.toString();
  }
}
