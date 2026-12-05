// code by jph
package ch.alpine.bridge.geo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public enum TileGraphics {
  ;
  public static void draw(Graphics graphics, TileServer tileServer, Dimension dimension, TilePixel origin) {
    MapImagesCache mapImagesCache = tileServer.cache();
    // check if all available
    Set<Tile> background = new HashSet<>();
    if (0 < origin.tile().z()) {
      int wid = origin.wid();
      // queue missing parents of tiles
      for (int pix = -origin.pix(); pix < dimension.width; pix += wid)
        for (int piy = -origin.piy(); piy < dimension.height; piy += wid) {
          TilePixel shift = origin.shiftCyclic(pix, piy);
          // getTile(...) buffers the image in cache for fast retrieval
          TileImage tileImage = mapImagesCache.getTile(shift.tile());
          if (Objects.isNull(tileImage))
            background.add(shift.tile().parent());
        }
    }
    {
      Optional<TilePixel> optional = origin.zoomOut();
      if (optional.isPresent()) {
        TilePixel coarse = optional.orElseThrow();
        int wid = coarse.wid();
        for (int ix = -coarse.pix(); ix < dimension.width; ix += wid)
          for (int iy = -coarse.piy(); iy < dimension.height; iy += wid) {
            TilePixel shift = coarse.shiftCyclic(ix, iy);
            Tile tile = shift.tile();
            if (background.contains(tile)) {
              TileImage tileImage = mapImagesCache.getTile(tile);
              if (Objects.nonNull(tileImage))
                graphics.drawImage(tileImage.bufferedImage(), ix, iy, wid, wid, null);
            }
          }
      }
    }
    // draw tiles of resolution
    {
      int wid = origin.wid();
      for (int pix = -origin.pix(); pix < dimension.width; pix += wid)
        for (int piy = -origin.piy(); piy < dimension.height; piy += wid) {
          Tile tile = origin.shiftCyclic(pix, piy).tile();
          TileImage tileImage = mapImagesCache.getTile(tile);
          if (Objects.nonNull(tileImage)) {
            graphics.drawImage(tileImage.bufferedImage(), pix, piy, wid, wid, null);
            // if (pngSize)
            // textContour.draw(tile + " " + tileImage.length(), pix, piy);
          }
          // if (DEBUG.get()) {
          // graphics.setColor(Color.RED);
          // graphics.drawRect(pix, piy, wid - 1, wid - 1);
          // }
        }
    }
    if (!background.isEmpty()) {
      graphics.setColor(new Color(255, 0, 0, 128 + 64));
      graphics.drawRect(1, 1, dimension.width - 3, dimension.height - 3);
    }
  }
}
