// code by jph
package ch.alpine.bridge.dict;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import ch.alpine.tensor.ext.PathName;
import ch.alpine.tensor.io.MathematicaFormat;

public class Dict {
  private static final int HEADER = 200;

  /** @param DONE to index-file
   * @param charset
   * @return
   * @throws IOException */
  public static Dict of(Path root, Charset charset) throws IOException {
    String name = root.getFileName().toString();
    Path path = root.resolve(name + ".index");
    PathName pathName = PathName.of(path);
    List<String> list = Files.readAllLines(path);
    Path base = pathName.withExtension("dict");
    if (!Files.exists(base)) {
      System.err.println("need to extract DZ file first!");
    }
    Dict dict = new Dict(name, Files.readAllBytes(base), charset);
    list.forEach(dict::register);
    return dict;
  }

  public static Dict of(Path path) throws IOException {
    return of(path, StandardCharsets.UTF_8);
  }

  private enum Dict64Decoder {
    INSTANCE;

    private final Map<Character, Integer> map = new HashMap<>();

    private Dict64Decoder() {
      String INDEX = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
      for (int i = 0; i < INDEX.length(); ++i)
        map.put(INDEX.charAt(i), i);
    }

    public long toValue(String string) {
      long result = 0;
      for (char c : string.toCharArray())
        result = (result << 6) | map.get(c); // multiply by 64 and add
      return result;
    }

    public int toIntValue(String string) {
      return Math.toIntExact(toValue(string));
    }
  }

  private record OfsLen(int ofs, int len) {
    static OfsLen of(String ofs, String len) {
      return new OfsLen( //
          Dict64Decoder.INSTANCE.toIntValue(ofs), //
          Dict64Decoder.INSTANCE.toIntValue(len));
    }

    static void main() {
      Pattern pattern = Pattern.compile("\\d\\. ");
      Matcher matcher = pattern.matcher("asd1. abd");
      IO.println(matcher.find());
    }
  }

  // ---
  private final String name;
  private final byte[] bytes;
  private final Charset charset;
  private final Map<String, List<OfsLen>> map = new HashMap<>();
  private final List<String> entries = new LinkedList<>();

  Dict(String name, byte[] bytes, Charset charset) {
    this.name = name;
    this.bytes = bytes;
    this.charset = charset;
  }

  /** @return for instance "eng-fra" */
  public String name() {
    return name;
  }

  private void register(String line) {
    String[] splits = line.split("\t");
    String entry = splits[0];
    OfsLen ofsLen = OfsLen.of(splits[1], splits[2]);
    if (HEADER <= ofsLen.ofs()) {
      if (!map.containsKey(entry))
        map.put(entry, new LinkedList<>());
      map.get(entry).add(ofsLen);
      String string = extract(ofsLen);
      entries.add(string);
    }
  }

  public Stream<String> lookup(String search) {
    return map.getOrDefault(search, List.of()).stream().map(this::extract);
  }

  public Stream<String> findIn(String search) {
    return entries.stream().filter(e -> e.contains(search));
  }

  String extract(OfsLen ofsLen) {
    return new String(bytes, ofsLen.ofs(), ofsLen.len(), charset);
  }

  public Set<String> keySet() {
    return map.keySet();
  }

  public Stream<String> keySet_stream() {
    return map.keySet().stream();
  }

  @Override
  public String toString() {
    return MathematicaFormat.concise(name, map.size());
  }
}
