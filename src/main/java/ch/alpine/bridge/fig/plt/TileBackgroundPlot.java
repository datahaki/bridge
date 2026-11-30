// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Optional;

import ch.alpine.bridge.fig.BackgroundPlotMarker;
import ch.alpine.bridge.fig.BaseShowable;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.grd.AxisMap;
import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.geo.GeoGraphics;
import ch.alpine.bridge.geo.TileServer;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

public class TileBackgroundPlot extends BaseShowable implements BackgroundPlotMarker {
  public static Showable of(TileServer tileServer) {
    return new TileBackgroundPlot(tileServer);
  }

  // ---
  private final TileServer tileServer;

  private TileBackgroundPlot(TileServer tileServer) {
    this.tileServer = tileServer;
  }

  @Override
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    Rectangle rectangle = showableConfig.rectangle();
    AxisMap axisMap = showableConfig.axisConfigY().axisMap();
    if (axisMap instanceof AxisMercator axisMercator) {
      GeoGraphics.draw(graphics, tileServer, rectangle, axisMercator.origin());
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
