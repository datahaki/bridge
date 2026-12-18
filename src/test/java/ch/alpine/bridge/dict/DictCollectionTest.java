// code by jph
package ch.alpine.bridge.dict;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.extern.UserName;

class DictCollectionTest {
  @Test
  void test() {
    assumeTrue(UserName.is("datahaki"));
    Path root = HomeDirectory.Database.resolve("freedict");
    DictCollection dictCollection = DictCollection.of(root);
    assertTrue(dictCollection.filters().contains(""));
    Optional<Dict> optional = dictCollection.filter("eng-fra").findFirst();
    Dict dict = optional.orElseThrow();
    dict.keySet_stream().limit(10).forEach(IO::println);
  }
}
