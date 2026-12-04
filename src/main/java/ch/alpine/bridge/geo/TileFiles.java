// code by jph
package ch.alpine.bridge.geo;

import java.nio.file.Path;
import java.util.HexFormat;

enum TileFiles {
  ;
  private static final HexFormat HEX_FORMAT = HexFormat.of();

  public static String filename(Tile tile) {
    return String.format("%d_%d_%d.png", tile.z(), tile.x(), tile.y());
  }

  public static Path path(Path root, Tile tile) {
    final String string = filename(tile);
    final short hash = (short) string.hashCode();
    final String hexx = HEX_FORMAT.toHexDigits(hash);
    return root.resolve(hexx.substring(0, 2), hexx.substring(2, 4), string);
  }
}
