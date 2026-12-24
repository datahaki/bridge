// code by jph
package ch.alpine.bridge.geo;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.TreeSet;

import javax.imageio.ImageIO;

import ch.alpine.bridge.io.URIRead;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.extern.LruCache;

public class TileImageCache {
  private static final Comparator<Tile> BY_Z_THEN_COORDS = Comparator //
      .comparingInt(Tile::z) //
      .thenComparingInt(Tile::x) //
      .thenComparingInt(Tile::y);
  private final Path root;
  private final MapUri mapUri;
  private final Fuse fuse = new Fuse(true);
  /** some bounded set of available images to prevent
   * re-reading from hard drive
   * 512 is sufficient */
  private final LruCache<Tile, TileImage> lruCache = new LruCache<>(256 * 2);
  /** queue for thread to download */
  private final NavigableSet<Tile> set = new TreeSet<>(BY_Z_THEN_COORDS);
  /** logic of thread */
  private final Runnable runnable = new Runnable() {
    @Override
    public void run() {
      while (true) {
        Tile tile;
        synchronized (set) {
          if (set.isEmpty())
            break;
          tile = set.getFirst();
        }
        download(tile);
        synchronized (set) {
          set.remove(tile);
        }
      }
      synchronized (runnable) {
        // IO.println("stop " + thread);
        thread = null;
      }
    }
  };
  /** non final thread */
  private Thread thread = null;

  public TileImageCache(Path root, MapUri mapUri) {
    this.root = root;
    this.mapUri = mapUri;
  }

  private void download(Tile tile) {
    Path path = path(tile);
    if (Files.isRegularFile(path))
      System.err.println("skip " + tile);
    else
      try {
        URI uri = mapUri.uri(tile.z(), tile.x(), tile.y());
        byte[] data = URIRead.of(uri); // throws Exception if offline
        Files.createDirectories(path.getParent());
        synchronized (root) {
          Files.write(path, data);
          IO.println("uri " + uri);
        }
        // ConnectException
      } catch (ConnectException exception) {
        if (fuse.getAndClear())
          System.err.println("ConnectException tile download failed.");
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  /** @param tile
   * @return buffered image that for open street/topo map is of type
   * {@link BufferedImage#TYPE_BYTE_INDEXED}, or null */
  public TileImage getTile(Tile tile) {
    synchronized (set) {
      if (set.contains(tile))
        return null;
    }
    synchronized (lruCache) {
      TileImage tileImage = lruCache.get(tile);
      if (Objects.nonNull(tileImage)) // image found in cache
        return tileImage;
    }
    {
      TileImage tileImage = readFile(tile);
      if (Objects.nonNull(tileImage))
        synchronized (lruCache) {
          lruCache.put(tile, tileImage);
          // IO.println("load " + lruCache.size() + " " + System.nanoTime());
          return tileImage;
        }
    }
    synchronized (set) {
      set.add(tile);
    }
    synchronized (runnable) {
      if (Objects.isNull(thread)) {
        thread = new Thread(runnable);
        thread.start();
      }
    }
    return null;
  }

  /** function checks if tile is available offline
   * if not, attempts to download tile and store to database
   * 
   * @param tile
   * @return image as in database, or null */
  private TileImage readFile(Tile tile) {
    Path path = path(tile);
    synchronized (root) {
      if (Files.isRegularFile(path)) {
        try {
          BufferedImage bufferedImage = ImageIO.read(path.toFile());
          if (Objects.nonNull(bufferedImage))
            return new TileImage(bufferedImage, Files.size(path));
        } catch (IOException exception) {
          System.err.println("corrupt: " + path);
        }
        try {
          Files.delete(path);
        } catch (IOException exception) {
          System.err.println("delete: " + path);
        }
      }
    }
    return null;
  }

  public boolean isAvailableOffline(Tile tile) {
    return Files.isRegularFile(path(tile));
  }

  /** @param tile
   * @return path to a file that may not exist */
  public Path path(Tile tile) {
    return TileFiles.path(root, tile);
  }

  public boolean isDownloadQueueEmpty() {
    synchronized (set) {
      return set.isEmpty();
    }
  }

  public void clearQueue() {
    synchronized (set) {
      set.clear();
    }
  }
}
