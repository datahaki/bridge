// code by jph
package ch.alpine.bridge.fig;

import java.awt.Container;

import ch.alpine.bridge.pro.ManipulateProvider;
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
