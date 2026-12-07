// code by jph
package ch.alpine.bridge.geo;

import java.net.URI;
import java.nio.file.Path;

import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.ext.Integers;

public enum TileServers implements TileServer {
  OpenStreetMap("https://tile.openstreetmap.org", 19),
  OpenTopoMap("https://a.tile.opentopomap.org", 17),
  OpenSeaMap("https://tiles.openseamap.org/seamark", 16), //
  Hash("https://tile.openstreetmap.org", 19),;

  private final String server;
  private final int z_max;
  private final TileImageCache tileImageCache;

  TileServers(String server, int z_max) {
    this.server = server;
    this.z_max = z_max;
    tileImageCache = new TileImageCache(path(), this);
  }

  @Override
  public URI uri(int z, int x, int y) {
    Integers.requireLessEquals(z, z_max);
    return URI.create(server + "/" + z + "/" + x + "/" + y + ".png");
  }

  @Override
  public int z_max() {
    return z_max;
  }

  @Override
  public TileImageCache tileImageCache() {
    return tileImageCache;
  }

  public Path path() {
    return HomeDirectory.Database.mk_dirs(name());
  }
}
