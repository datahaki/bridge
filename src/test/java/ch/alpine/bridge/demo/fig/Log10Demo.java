// code by jph
package ch.alpine.bridge.demo.fig;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.grd.AxisMaps;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class Log10Demo extends ShowManipulate {
  public Clip clip = Clips.interval(1, 2);

  @Override
  public Show getShow() {
    Show show = new Show();
    show.add(ListPlot.of(Tensors.of(
        //
        Tensors.of(RealScalar.ZERO, clip.max()), //
        Tensors.of(RealScalar.ONE, clip.min())
    //
    )));
    show.showOptions.axisOptionsY.axisMap = AxisMaps.LOG10;
    return show;
  }

  static void main() {
    new Log10Demo().runStandalone();
  }
}
