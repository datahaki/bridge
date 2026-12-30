// code by jph
package ch.alpine.bridge.dict;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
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
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

import ch.alpine.extern.PathName;
import ch.alpine.tensor.io.MathematicaFormat;

public class Dict {
  private static final int HEADER = 200;

  /** @param DONE to index-file
   * @param charset
   * @return
   * @throws IOException */
  public static Dict of(Path root, Charset charset) throws IOException {
    final String name = root.getFileName().toString();
    final Path path = root.resolve(name + ".index");
    final PathName pathName = PathName.of(path);
    byte[] bytes = null;
    Path dict_dz = pathName.withExtension("dict.dz");
    Path deflate = pathName.withExtension("dict");
    if (Files.exists(dict_dz)) {
      long size = Files.size(dict_dz);
      try (GZIPInputStream gzip = new GZIPInputStream(Files.newInputStream(dict_dz))) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.toIntExact(size * 2));
        byte[] buffer = new byte[8192];
        int len;
        while ((len = gzip.read(buffer)) != -1)
          out.write(buffer, 0, len);
        bytes = out.toByteArray();
      }
    } else //
    if (Files.exists(deflate)) {
      bytes = Files.readAllBytes(deflate);
    } else
      throw new FileNotFoundException(dict_dz.toString());
    Dict dict = new Dict(name, bytes, charset);
    List<String> list = Files.readAllLines(path);
    list.forEach(dict::register);
    return dict;
  }

  public static Dict of(Path path) throws IOException {
    return of(path, StandardCharsets.UTF_8);
  }

  private record OfsLen(int ofs, int len) {
    public static OfsLen of(String ofs, String len) {
      return new OfsLen( //
          Base64Decoder.INSTANCE.toIntValue(ofs), //
          Base64Decoder.INSTANCE.toIntValue(len));
    }
  }

  // ---
  private final String name;
  private final byte[] bytes;
  private final Charset charset;
  private final Map<String, List<OfsLen>> map = new HashMap<>();
  private final List<String> entries = new LinkedList<>();

  private Dict(String name, byte[] bytes, Charset charset) {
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
    return MathematicaFormat.concise("Dict", name, map.size());
  }
}
