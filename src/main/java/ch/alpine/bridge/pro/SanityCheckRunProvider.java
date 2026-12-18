// code by jph
package ch.alpine.bridge.pro;

import java.awt.Container;
import java.awt.Window;
import java.util.function.Consumer;

import ch.alpine.bridge.awt.OffscreenRender;
import ch.alpine.bridge.cgr.InstanceRecord;
import ch.alpine.bridge.io.AnsiStyle;
import ch.alpine.bridge.io.ConsoleLogger;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.qty.Timing;

/** DO NOT USE IN THE APPLICATION LAYER */
public class SanityCheckRunProvider implements Consumer<InstanceRecord<RunProvider>> {
  protected static final int SIZE = 800;

  @Override
  public final void accept(InstanceRecord<RunProvider> instanceRecord) {
    ConsoleLogger.INFO.github("Running " + AnsiStyle.BOLD.wrap(instanceRecord));
    Timing timing = Timing.started();
    RunProvider runProvider = instanceRecord.supplier().get();
    switch (runProvider) {
    case WindowProvider windowProvider -> check(windowProvider);
    case ManipulateProvider manipulateProvider -> check(manipulateProvider);
    case VoidProvider voidProvider -> check(voidProvider);
    }
    ConsoleLogger.INFO.github("Time elapsed: " + timing.seconds().maps(DecimalForm._3));
  }

  /** function renders content of window offscreen
   * 
   * @param windowProvider */
  protected void check(WindowProvider windowProvider) {
    Window window = windowProvider.getWindow();
    window.setSize(SIZE, SIZE);
    OffscreenRender.of(window);
  }

  /** @param manipulateProvider */
  protected void check(ManipulateProvider manipulateProvider) {
    Container container = manipulateProvider.getContainer();
    container.setSize(SIZE, SIZE);
    OffscreenRender.of(container);
  }

  /** @param voidProvider */
  protected void check(VoidProvider voidProvider) {
    voidProvider.runStandalone();
  }
}
