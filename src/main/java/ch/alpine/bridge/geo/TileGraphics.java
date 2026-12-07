// code by jph
package ch.alpine.bridge.geo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record TileGraphics(Dimension dimension) {
  public void draw(Graphics graphics, TileServer tileServer, TilePixel origin) {
    MapImagesCache mapImagesCache = tileServer.cache();
    // check if all tiles are available
    // for any missing tile, queue the parent tile for drawing
    Set<Tile> background = new HashSet<>();
    if (0 < origin.tile().z()) {
      for (TilePixel shift : tiles(origin)) {
        TileImage tileImage = mapImagesCache.getTile(shift.tile());
        if (Objects.isNull(tileImage))
          background.add(shift.tile().parent());
      }
    }
    {
      Optional<TilePixel> optional = origin.zoomOut();
      if (optional.isPresent())
        for (TilePixel tilePixel : tiles(optional.orElseThrow())) {
          Tile tile = tilePixel.tile();
          if (background.contains(tile)) {
            TileImage tileImage = mapImagesCache.getTile(tile);
            if (Objects.nonNull(tileImage))
              graphics.drawImage( //
                  tileImage.bufferedImage(), //
                  tilePixel.pix(), tilePixel.piy(), //
                  tilePixel.wid(), tilePixel.wid(), null);
          }
        }
    }
    // draw tiles of resolution
    {
      for (TilePixel tilePixel : tiles(origin)) {
        TileImage tileImage = mapImagesCache.getTile(tilePixel.tile());
        if (Objects.nonNull(tileImage))
          graphics.drawImage( //
              tileImage.bufferedImage(), //
              tilePixel.pix(), tilePixel.piy(), //
              tilePixel.wid(), tilePixel.wid(), null);
      }
    }
    if (!background.isEmpty()) {
      graphics.setColor(new Color(255, 0, 0, 128 + 64));
      graphics.drawRect(1, 1, dimension.width - 3, dimension.height - 3);
    }
  }

  private Collection<TilePixel> tiles(TilePixel origin) {
    List<TilePixel> list = new LinkedList<>();
    int wid = origin.wid();
    for (int pix = -origin.pix(); pix < dimension.width; pix += wid)
      for (int piy = -origin.piy(); piy < dimension.height; piy += wid)
        list.add(origin.shiftCyclic(pix, piy).hijack(pix, piy));
    return list;
  }
}
