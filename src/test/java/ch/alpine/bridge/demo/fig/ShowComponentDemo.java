// code by jph
package ch.alpine.bridge.demo.fig;

import java.awt.Container;
import java.awt.Font;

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
import ch.alpine.bridge.util.FlagSet;

@ReflectionMarker
class ShowComponentDemo implements ManipulateProvider {
  public Showcases showDemos = Showcases.Axes;
  public Font font = new JPanel().getFont();

  @ReflectionMarker
  static class OptUser {
    public Boolean zoom = true;
    public Boolean pan = true;

    void decorate(FlagSet<Option> set) {
      set.set(Option.PAN, pan);
      set.set(Option.ZOOM, zoom);
    }
  }

  public final OptUser optUserX = new OptUser();
  public final OptUser optUserY = new OptUser();

  @ReflectionMarker
  static class OptAxis {
    public Boolean axis = true;
    public Boolean grid = true;

    void decorate(AxisOptions axisOptions) {
      axisOptions.flags.set(AxisOption.TICK, axis);
      axisOptions.flags.set(AxisOption.GRID, grid);
    }
  }

  public final OptAxis optAxisX = new OptAxis();
  public final OptAxis optAxisY = new OptAxis();

  @ReflectionMarker
  static class OptShow {
    public Boolean framed = true;
    public Boolean units = true;
    public Boolean legend = true;

    void decorate(Show show) {
      show.showOptions.flags.set(ShowOption.FRAMED, framed);
      show.showOptions.flags.set(ShowOption.UNIT_MAPPING, units);
      show.showOptions.flags.set(ShowOption.LEGEND, legend);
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
    optUserX.decorate(showComponent.flags_x);
    optUserY.decorate(showComponent.flags_y);
    return showComponent;
  }

  static void main() {
    new ShowComponentDemo().runStandalone();
  }
}
