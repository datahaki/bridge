// code by jph
package ch.alpine.bridge.util;

import java.util.ArrayList;
import java.util.List;

public class RingBuffer<T> {
  private final List<T> list;
  private final int capacity;
  private int index_poke = 0;

  public RingBuffer(int capacity) {
    list = new ArrayList<>(capacity);
    this.capacity = capacity;
  }

  public void append(T element) {
    if (list.size() < capacity) {
      list.add(element);
    } else {
      list.set(index_poke++, element);
      index_poke %= capacity;
    }
  }

  public int size() {
    return list.size();
  }

  public boolean isEmpty() {
    return list.isEmpty();
  }

  public T get(int index) {
    return list.get(index);
  }

  @Override
  public String toString() {
    return list.toString();
  }
}
