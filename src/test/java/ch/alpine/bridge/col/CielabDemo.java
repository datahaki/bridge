// code by jph
package ch.alpine.bridge.col;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class CielabDemo extends ShowManipulate {
  @Override
  public Show getShow() {
    Clip clip = Clips.unit();
    Tensor domain = Subdivide.increasing(clip, 50);
    Show show = new Show();
    show.setShowLabel("Cielabf");
    show.add(ListLinePlot.of(domain.maps(Cielabf::forward), domain));
    show.add(Plot.of(Cielabf::inverse, clip));
    return show;
  }

  static void main() {
    new CielabDemo().runStandalone();
  }
}
