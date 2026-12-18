// code by jph
package ch.alpine.bridge.dict;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.extern.UserName;

class DictDiscoveryTest {
  @Test
  void test() {
    assumeTrue(UserName.is("datahaki"));
    Path root = HomeDirectory.Database.resolve("freedict");
    List<Dict> list = DictCollection.of(root).filter("").toList();
    for (Dict dict : list) {
      IO.println("\n\n" + dict + " -------------");
      dict.keySet_stream().limit(10).forEach(IO::println);
    }
  }
}
