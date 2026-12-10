// code by jph
package ch.alpine.bridge.dict;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.ext.UserName;

class DictDiscoveryTest {
  @Test
  void test() {
    assertTrue(UserName.is("datahaki"));
    Path root = HomeDirectory.Database.resolve("freedict");
    List<Dict> list = DictCollection.of(root).filter("").toList();
    for (Dict dict : list) {
      IO.println("\n\n" + dict + " -------------");
      dict.keySet_stream().limit(10).forEach(IO::println);
    }
  }
}
