// code by jph
package ch.alpine.bridge.geo;

import java.awt.Container;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.DensityPlot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

@ReflectionMarker
class TilePixelCbbDemo implements ManipulateProvider {
  public Integer z = 5;
  public Integer x = 3;
  public Integer y = 7;
  public Integer wid = 256;
  public Integer pix = 231;
  public Integer piy = 120;

  @Override
  public Container getContainer() {
    TilePixel tilePixel = new TilePixel(new Tile(z, x, y), wid, pix, piy);
    CoordinateBoundingBox cbb = tilePixel.cbb();
    Show showX = new Show();
    showX.add(DensityPlot.of((lon, lat) -> RealScalar.of(TilePixel.from(z, wid, lon, lat).orElseThrow().pix()), cbb));
    Show showY = new Show();
    showY.add(DensityPlot.of((lon, lat) -> RealScalar.of(TilePixel.from(z, wid, lon, lat).orElseThrow().piy()), cbb));
    return ShowGridComponent.of(List.of(showX, showY));
  }

  static void main() {
    new TilePixelCbbDemo().runStandalone();
  }
}
