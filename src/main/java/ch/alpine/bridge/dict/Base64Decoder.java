// code by jph
package ch.alpine.bridge.dict;

import java.util.HashMap;
import java.util.Map;

/** general functionality, but not sure if used anywhere else */
enum Base64Decoder {
  INSTANCE;

  private final Map<Character, Integer> map = new HashMap<>(128);
  private final String INDEX = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

  private Base64Decoder() {
    for (int i = 0; i < INDEX.length(); ++i)
      map.put(INDEX.charAt(i), i);
  }

  /** @param string for instance "aAZz09+/"
   * @return */
  public long toValue(String string) {
    long result = 0;
    for (char c : string.toCharArray())
      result = (result << 6) | map.get(c); // multiply by 64 and add
    return result;
  }

  /** @param string
   * @return */
  public int toIntValue(String string) {
    return Math.toIntExact(toValue(string));
  }

  /** @param value
   * @return */
  public String toString(long value) {
    StringBuilder stringBuilder = new StringBuilder();
    while (value != 0) {
      stringBuilder.insert(0, INDEX.charAt((int) (value & 0x3fL)));
      value >>>= 6L;
    }
    return stringBuilder.toString();
  }
}
