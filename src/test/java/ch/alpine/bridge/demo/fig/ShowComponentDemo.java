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
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class ShowComponentDemo implements ManipulateProvider {
  public Showcases showDemos = Showcases.Axes;
  public Font font = new JPanel().getFont();

  @ReflectionMarker
  class OptShow {
    public Boolean framed = true;
    public Boolean axis_x = true;
    public Boolean grid_x = true;
    public Boolean axis_y = true;
    public Boolean grid_y = true;

    void decorate(Show show) {
      show.set(ShowOption.FRAMED, framed);
      show.showOptions.axisOptionsX.set(AxisOption.TICK, axis_x);
      show.showOptions.axisOptionsX.set(AxisOption.GRID, grid_x);
      show.showOptions.axisOptionsY.set(AxisOption.TICK, axis_y);
      show.showOptions.axisOptionsY.set(AxisOption.GRID, grid_y);
    }
  }

  public final OptShow optShow = new OptShow();

  @ReflectionMarker
  class OptPlot {
    public Boolean strict = false;
    public Boolean sequential = false;

    void decorate(Showable showable) {
      showable.set(PlotOption.STRICT, strict);
      showable.set(PlotOption.SEQUENTIAL, sequential);
    }
  }

  public final OptPlot optPlot = new OptPlot();
  // ---
  public Boolean xZoom = true;
  public Boolean xPan = true;
  public Boolean yZoom = true;
  public Boolean yPan = true;
  // ---
  private final ShowComponent showComponent = new ShowComponent();

  @Override
  public Container getContainer() {
    showComponent.setFont(font);
    Show show = showDemos.getShow();
    optShow.decorate(show);
    show.showables().forEach(optPlot::decorate);
    showComponent.setShow(show);
    showComponent.setOptionX(Option.PAN, xPan);
    showComponent.setOptionX(Option.ZOOM, xZoom);
    showComponent.setOptionY(Option.PAN, yPan);
    showComponent.setOptionY(Option.ZOOM, yZoom);
    return showComponent;
  }

  static void main() {
    new ShowComponentDemo().runStandalone();
  }
}
