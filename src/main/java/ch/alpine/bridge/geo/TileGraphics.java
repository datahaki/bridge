// code by jph
package ch.alpine.bridge.geo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import ch.alpine.tensor.ext.Integers;

public record TileGraphics(Dimension dimension) {
  private static final Color FALLBACK = new Color(255, 0, 0, 128 + 64);

  /** renders area of given dimension with map tiles from given tileServer
   * algorithm falls back to coarser resolution until all pixels are covered
   * 
   * @param graphics
   * @param tileServer
   * @param origin tile pixel at point (0,0), i.e. top left corner and
   * intended resolution */
  public void draw(Graphics graphics, TileServer tileServer, TilePixel origin) {
    TileImageCache tileImageCache = tileServer.tileImageCache();
    Deque<TilePixel> deque = new ArrayDeque<>();
    boolean framed = false;
    Set<Tile> set = new HashSet<>();
    while (true) {
      for (TilePixel shift : tiles(origin)) {
        TileImage tileImage = tileImageCache.getTile(shift.tile());
        if (Objects.isNull(tileImage)) { // image not available
          if (0 < origin.tile().z())
            set.add(shift.tile().parent()); // request parent tile
        } else
          deque.push(shift);
      }
      if (set.isEmpty())
        break;
      framed = true;
      Optional<TilePixel> optional = origin.zoomOut();
      if (optional.isEmpty())
        break;
      origin = optional.orElseThrow();
      set.clear();
    }
    while (!deque.isEmpty()) {
      TilePixel tilePixel = deque.pop();
      TileImage tileImage = tileImageCache.getTile(tilePixel.tile());
      graphics.drawImage( //
          tileImage.bufferedImage(), //
          tilePixel.pix(), tilePixel.piy(), //
          tilePixel.wid(), tilePixel.wid(), null);
    }
    if (framed) {
      graphics.setColor(FALLBACK);
      graphics.drawRect(1, 1, dimension.width - 3, dimension.height - 3);
    }
  }

  private Collection<TilePixel> tiles(TilePixel origin) {
    int wid = Integers.requirePositive(origin.wid());
    List<TilePixel> list = new ArrayList<>();
    for (int pix = -origin.pix(); pix < dimension.width; pix += wid)
      for (int piy = -origin.piy(); piy < dimension.height; piy += wid)
        list.add(origin.shiftCyclic(pix, piy).hijack(pix, piy));
    return list;
  }
}
