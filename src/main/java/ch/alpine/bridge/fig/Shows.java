// code by jph
package ch.alpine.bridge.fig;

import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServer;
import ch.alpine.bridge.geo.TileServers;

public enum Shows {
  ;
  public static Show undecorated(Show show) {
    show.showOptions.flags.clear();
    show.showOptions.axisOptionsX.flags.clear();
    show.showOptions.axisOptionsY.flags.clear();
    return show;
  }

  public static Show tile(TileServer tileServer) {
    Show show = new Show();
    show.add(TileBackgroundPlot.of(tileServer));
    // TODO this mechanism is not final
    show.showOptions.axisOptionsY.axisMap = new AxisMercator(new TilePixel(new Tile(0, 0, 0), 256, 0, 0));
    show.showOptions.axisOptionsY.flags.set(AxisOption.INCR, false);
    return show;
  }

  public static Show openStreetMap() {
    return tile(TileServers.OpenStreetMap);
  }
}
