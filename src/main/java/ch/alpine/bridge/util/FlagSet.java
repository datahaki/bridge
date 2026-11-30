// code by jph, gemini
package ch.alpine.bridge.util;

import java.io.Serializable;
import java.util.EnumSet;
import java.util.Set;

public class FlagSet<E extends Enum<E>> implements Serializable {
  public static <E extends Enum<E>> FlagSet<E> allOf(Class<E> enumType) {
    return new FlagSet<>(EnumSet.allOf(enumType));
  }

  public static <E extends Enum<E>> FlagSet<E> noneOf(Class<E> enumType) {
    return new FlagSet<>(EnumSet.noneOf(enumType));
  }

  private final Set<E> set;

  private FlagSet(EnumSet<E> set) {
    this.set = set;
  }

  public void set(E option, boolean enabled) {
    if (enabled)
      set.add(option);
    else
      set.remove(option);
  }

  public boolean add(E option) {
    return set.add(option);
  }

  public boolean contains(E option) {
    return set.contains(option);
  }

  @Override
  public String toString() {
    return set.toString();
  }
}
