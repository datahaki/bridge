// code by jph
package ch.alpine.bridge.pro;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.FieldsEditor;
import ch.alpine.bridge.ref.util.PanelFieldsEditor;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Manipulate.html">Manipulate</a> */
public class Manipulate {
  /** @param object
   * @param function
   * @return */
  public static JFrame asFrame(Object object, Supplier<Container> function) {
    return new Manipulate(object, function).jFrame;
  }

  private static final Map<Object, FieldsEditor> MAP = new IdentityHashMap<>();

  public static void update(Object object) {
    FieldsEditor fieldsEditor = MAP.get(object);
    if (Objects.nonNull(fieldsEditor))
      fieldsEditor.updateJComponents();
  }

  @ReflectionMarker
  public class ManipulateConfig {
    public final WindowBounds windowBounds = new WindowBounds();
    public Integer dividerLocation = null;
  }

  // ---
  private final JFrame jFrame = new JFrame();
  private final PanelFieldsEditor panelFieldsEditor;
  private final JPanel jPanel = new JPanel(new BorderLayout());
  private Container container_prev = null;

  private Manipulate(Object object, Supplier<Container> function) {
    JSplitPane jSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
    jSplitPane.setContinuousLayout(true);
    jPanel.add(BorderLayout.CENTER, container_prev = Objects.requireNonNull(function.get()));
    jSplitPane.setRightComponent(jPanel);
    JPanel editor = new JPanel(new BorderLayout());
    editor.add(BorderLayout.NORTH, CopyExportToolbar.of(jSplitPane));
    panelFieldsEditor = PanelFieldsEditor.single(object);
    JScrollPane jScrollPane = panelFieldsEditor.createJScrollPane();
    // jScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    editor.add(BorderLayout.CENTER, jScrollPane);
    jSplitPane.setLeftComponent(editor);
    panelFieldsEditor.addUniversalListener(() -> receive(function.get()));
    jSplitPane.setDividerSize(FieldsEditorParam.GLOBAL.jSplitPane_dividerSize);
    jFrame.setContentPane(jSplitPane);
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    {
      ResourceLocator resourceLocator = ResourceLocator.of(object.getClass());
      ManipulateConfig manipulateConfig = resourceLocator.tryLoad(new ManipulateConfig());
      manipulateConfig.windowBounds.persistent(jFrame);
      jFrame.addWindowListener(new WindowAdapter() {
        @Override
        public void windowOpened(WindowEvent windowEvent) {
          if (MAP.containsKey(object))
            System.err.println("simultaneous edits not supported yet");
          MAP.put(object, panelFieldsEditor);
          Integer integer = manipulateConfig.dividerLocation;
          if (Objects.nonNull(integer)) {
            jSplitPane.setDividerLocation(integer);
            // IO.println("setDividerLocation=" + integer);
          }
        }

        @Override
        public void windowClosed(WindowEvent windowEvent) {
          manipulateConfig.dividerLocation = jSplitPane.getDividerLocation();
          resourceLocator.trySave(manipulateConfig);
          MAP.remove(object);
        }
      });
    }
  }

  public void updateJComponents() {
    panelFieldsEditor.updateJComponents();
  }

  private void receive(Container container_next) {
    Objects.requireNonNull(container_next);
    if (container_prev == container_next) {
      // more advanced updates such as viewport revalidate
      // can be done inside the supplier
      container_prev.repaint();
    } else {
      jPanel.removeAll();
      jPanel.add(BorderLayout.CENTER, container_prev = container_next);
      jPanel.validate();
    }
  }
}
