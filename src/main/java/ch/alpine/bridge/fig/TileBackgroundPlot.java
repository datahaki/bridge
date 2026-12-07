// code by jph
package ch.alpine.bridge.fig;

import java.awt.Graphics2D;
import java.util.Optional;

import ch.alpine.bridge.fig.grd.AxisMap;
import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.geo.TileGraphics;
import ch.alpine.bridge.geo.TileServer;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

class TileBackgroundPlot extends BaseShowable implements BackgroundPlotMarker {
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
    AxisMap axisMap = showableConfig.axisConfigY().axisMap();
    if (axisMap instanceof AxisMercator axisMercator)
      new TileGraphics(showableConfig.rectangle().getSize()) //
          .draw(graphics, tileServer, axisMercator.origin());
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
