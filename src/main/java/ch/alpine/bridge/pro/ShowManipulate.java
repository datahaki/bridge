// code by jph
package ch.alpine.bridge.pro;

import java.awt.Container;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowComponent;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public abstract class ShowManipulate implements ManipulateProvider {
  /** access to this field is discouraged */
  protected final ShowComponent showComponent = new ShowComponent();

  protected abstract Show getShow();

  @Override
  public final Container getContainer() {
    showComponent.setShow(getShow());
    return showComponent;
  }
}
