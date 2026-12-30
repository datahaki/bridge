// code by jph
package ch.alpine.bridge.dict;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Unprotect;

class DictTest {
  @Test
  void test() throws IOException {
    Path path = Unprotect.resourcePath("ch/alpine/bridge/dict/spa-eng");
    Dict dict = Dict.of(path);
    {
      List<String> list = dict.findIn("casa").toList();
      assertFalse(list.isEmpty());
    }
    {
      List<String> list = dict.lookup("casa").toList();
      assertEquals(list.size(), 1);
    }
    Set<String> keySet = dict.keySet();
    assertTrue(keySet.contains("bailar"));
    assertEquals(dict.toString(), "Dict[spa-eng, 4500]");
  }
}
