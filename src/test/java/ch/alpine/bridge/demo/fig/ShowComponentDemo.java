// code by jph
package ch.alpine.bridge.demo.fig;

import java.awt.Container;
import java.awt.Font;
import java.util.Set;

import javax.swing.JPanel;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowComponent;
import ch.alpine.bridge.fig.ShowComponent.Option;
import ch.alpine.bridge.fig.ShowOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.fig.grd.AxisOptions;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class ShowComponentDemo implements ManipulateProvider {
  public Showcases showDemos = Showcases.Axes;
  public Font font = new JPanel().getFont();

  @ReflectionMarker
  static class OptAxis {
    public Boolean axis = true;
    public Boolean grid = true;
    public Boolean zoom = true;
    public Boolean pan = true;

    void decorate(AxisOptions axisOptions) {
      axisOptions.flags.set(AxisOption.TICK, axis);
      axisOptions.flags.set(AxisOption.GRID, grid);
    }

    void decorate(Set<Option> set) {
      if (pan)
        set.add(Option.PAN);
      else
        set.remove(Option.PAN);
      if (zoom)
        set.add(Option.ZOOM);
      else
        set.remove(Option.ZOOM);
    }
  }

  public final OptAxis optAxisX = new OptAxis();
  public final OptAxis optAxisY = new OptAxis();

  @ReflectionMarker
  static class OptShow {
    public Boolean framed = true;

    void decorate(Show show) {
      show.set(ShowOption.FRAMED, framed);
    }
  }

  public final OptShow optShow = new OptShow();

  @ReflectionMarker
  static class OptPlot {
    public Boolean strict = false;
    public Boolean sequential = false;

    void decorate(Showable showable) {
      showable.set(PlotOption.STRICT, strict);
      showable.set(PlotOption.SEQUENTIAL, sequential);
    }
  }

  public final OptPlot optPlot = new OptPlot();
  // ---
  private final ShowComponent showComponent = new ShowComponent();

  @Override
  public Container getContainer() {
    showComponent.setFont(font);
    Show show = showDemos.getShow();
    optShow.decorate(show);
    optAxisX.decorate(show.showOptions.axisOptionsX);
    optAxisY.decorate(show.showOptions.axisOptionsY);
    show.showables().forEach(optPlot::decorate);
    showComponent.setShow(show);
    optAxisX.decorate(showComponent.set_x);
    optAxisY.decorate(showComponent.set_y);
    return showComponent;
  }

  static void main() {
    new ShowComponentDemo().runStandalone();
  }
}
