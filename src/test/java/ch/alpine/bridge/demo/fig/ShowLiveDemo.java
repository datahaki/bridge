// code by jph
package ch.alpine.bridge.demo.fig;

import java.awt.Container;
import java.util.Timer;
import java.util.TimerTask;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowComponent;
import ch.alpine.bridge.fig.plt.TsPlot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;
import ch.alpine.tensor.qty.DateTime;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.tmp.ResamplingMethod;
import ch.alpine.tensor.tmp.TimeSeries;

@ReflectionMarker
class ShowLiveDemo implements ManipulateProvider {
  private final TimeSeries timeSeries = TimeSeries.empty(ResamplingMethod.LINEAR_INTERPOLATION);
  private final Show show = new Show();
  private final ShowComponent showComponent = new ShowComponent();
  // ---
  private final Timer timer = new Timer();

  public ShowLiveDemo() {
    show.add(TsPlot.of(timeSeries)).setLabel("time series");
    showComponent.setShow(show);
    timer.schedule(new TimerTask() {
      @Override
      public void run() {
        timeSeries.insert(DateTime.now(), RandomVariate.of(NormalDistribution.standard()));
        show.setCbbNonDegenerate(CoordinateBoundingBox.of(timeSeries.domain(), Clips.absolute(3)));
        showComponent.repaint();
        // System.out.println("repaint");
      }
    }, 1000, 100);
  }

  @Override
  public Container getContainer() {
    return showComponent;
  }

  @Override
  public void windowClosed() {
    timer.cancel();
  }

  static void main() {
    new ShowLiveDemo().runStandalone();
  }
}
