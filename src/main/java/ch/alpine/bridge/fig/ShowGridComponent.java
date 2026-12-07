// code by jph
package ch.alpine.bridge.fig;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import ch.alpine.bridge.awt.ColumnPanel;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Round;
import ch.alpine.tensor.sca.pow.Sqrt;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/GraphicsGrid.html">GraphicsGrid</a> */
public enum ShowGridComponent {
  ;
  /** @param list non-empty
   * @return
   * @throws Exception if list is empty */
  public static JComponent of(List<Show> list) {
    if (list.size() == 1) {
      ShowComponent showComponent = new ShowComponent();
      showComponent.setShow(list.get(0));
      return showComponent;
    }
    Scalar sqrt = Sqrt.FUNCTION.apply(RealScalar.of(list.size()));
    int cols = Round.intValueExact(sqrt);
    int rows = Ceiling.intValueExact(sqrt);
    JPanel grid = new JPanel(new GridLayout(rows, cols));
    for (Show show : list) {
      ShowComponent showComponent = new ShowComponent();
      showComponent.setShow(show);
      grid.add(showComponent);
    }
    return grid;
  }

  public static JComponent of(Show... shows) {
    return of(List.of(shows));
  }

  public static JComponent column(List<Show> list, Dimension dimension) {
    JPanel jPanel = new ColumnPanel();
    for (Show show : list) {
      ShowComponent showComponent = new ShowComponent();
      showComponent.setShow(show);
      showComponent.setPreferredSize(dimension);
      jPanel.add(showComponent);
    }
    return new JScrollPane(jPanel);
  }

  @ReflectionMarker
  private static record Inner(Container container) implements ManipulateProvider {
    @Override
    public Container getContainer() {
      return container;
    }
  }

  /** non-blocking
   * 
   * @param list
   * @return */
  public static JFrame asJFrame(List<Show> list) {
    return new Inner(ShowGridComponent.of(list)).runWithin();
  }
}
