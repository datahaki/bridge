// code by jph
package ch.alpine.bridge.dict;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.extern.UserName;
import ch.alpine.tensor.Unprotect;

class DictDiscoveryTest {
  @Test
  void testLocal() {
    Path path = Unprotect.resourcePath("ch/alpine/bridge/dict");
    List<Dict> list = DictCollection.of(path).filter("").toList();
    Dict dict = list.get(0);
    Stream<String> stream = dict.lookup("casa");
    List<String> list2 = stream.toList();
    assertEquals(list2.size(), 1);
  }

  @Test
  void testDatahaki() {
    assumeTrue(UserName.is("datahaki"));
    Path path = HomeDirectory.Database.resolve("freedict");
    List<Dict> list = DictCollection.of(path).filter("").toList();
    for (Dict dict : list) {
      {
        dict.lookup("house").toList();
      }
      {
        dict.keySet_stream().limit(10).toList();
      }
    }
  }
}
