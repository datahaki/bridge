// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.fig.BackgroundPlotMarker;
import ch.alpine.bridge.fig.BaseShowable;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.geo.GeoFit;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TileImage;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServer;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

public class GeoPlot extends BaseShowable implements BackgroundPlotMarker {
  public static Showable of(TileServer tileServer) {
    return new GeoPlot(tileServer);
  }

  // ---
  private final TileServer tileServer;

  private GeoPlot(TileServer tileServer) {
    this.tileServer = tileServer;
  }

  @Override
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    Rectangle rectangle = showableConfig.rectangle();
    Dimension dimension = rectangle.getSize();
    CoordinateBoundingBox cbb = showableConfig.cbb();
    IO.println(cbb);
    Optional<TilePixel> optional = GeoFit.fitBoundingBox(showableConfig.rectangle(), cbb);
    if (optional.isPresent()) {
      TilePixel origin = optional.orElseThrow();
int wid = origin.wid();
      //      TileImage tileImage = tileServer.cache().getTile(tilePixel.tile());
//      graphics.drawImage(tileImage.bufferedImage(), rectangle.x, rectangle.y, null);
//    
      for (int pix = -origin.pix(); pix < dimension.width; pix += wid)
        for (int piy = -origin.piy(); piy < dimension.height; piy += wid) {
          Tile tile = origin.shift(pix, piy).tile();
          TileImage tileImage = tileServer.cache().getTile(tile);
          if (Objects.nonNull(tileImage)) {
            graphics.drawImage(tileImage.bufferedImage(), pix, piy, wid, wid, null);
            // if (pngSize)
            // textContour.draw(tile + " " + tileImage.length(), pix, piy);
          }
        }

    
    }
  }

  @Override
  public void tender(ShowableConfig showableConfig, Graphics2D graphics) {
    // render nothing
  }

  @Override
  public Optional<CoordinateBoundingBox> fullPlotRange() {
    return Optional.empty();
  }

  @Override
  public void setAlpha(int alpha) {
    // ignored
  }
}
