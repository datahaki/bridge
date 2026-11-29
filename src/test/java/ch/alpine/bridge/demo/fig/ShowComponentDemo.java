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
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class ShowComponentDemo implements ManipulateProvider {
  public Showcases showDemos = Showcases.Axes;
  public Font font = new JPanel().getFont();
  public Boolean framed = true;
  public Boolean axis_x = true;
  public Boolean grid_x = true;
  public Boolean axis_y = true;
  public Boolean grid_y = true;
  public Boolean xZoom = true;
  public Boolean xPan = true;
  public Boolean yZoom = true;
  public Boolean yPan = true;
  public Boolean sequential = false;
  private final ShowComponent showComponent = new ShowComponent();

  @Override
  public Container getContainer() {
    showComponent.setFont(font);
    Show show = showDemos.getShow();
    show.set(ShowOption.FRAMED, framed);
    show.showOptions.axisOptionsX.set(AxisOption.TICK, axis_x);
    show.showOptions.axisOptionsX.set(AxisOption.GRID, grid_x);
    show.showOptions.axisOptionsY.set(AxisOption.TICK, axis_y);
    show.showOptions.axisOptionsY.set(AxisOption.GRID, grid_y);
    show.showables().forEach(s -> s.set(PlotOption.SEQUENTIAL, sequential));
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
