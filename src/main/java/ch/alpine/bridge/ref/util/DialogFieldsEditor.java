// code by jph
package ch.alpine.bridge.ref.util;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.CtrlW;
import ch.alpine.bridge.awt.ScreenRectangles;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.FieldsEditorParam;

/** the standalone dialog allows the user to modify the contents of the given object
 * (changes take effect immediately) and finally decide whether to affirm or cancel. */
public class DialogFieldsEditor extends JDialog {
  private static final int MARGIN_WIDTH = 200;
  private static final int MARGIN_HEIGHT = 60;

  /** @param parentComponent may be null
   * @param object non-null
   * @param title of dialog window, may be null
   * @return */
  public static DialogFieldsEditor show(Component parentComponent, Object object, String title) {
    return show(parentComponent, object, title, null);
  }

  /** @param parentComponent
   * @param object non-null
   * @param title
   * @param consumer
   * @return */
  public static DialogFieldsEditor show(Component parentComponent, Object object, String title, Consumer<Object> consumer) {
    DialogFieldsEditor dialogFieldsEditor = new DialogFieldsEditor(parentComponent, title, false, object);
    dialogFieldsEditor.setLocationRelativeTo(parentComponent);
    if (Objects.nonNull(consumer))
      WindowClosed.runs(dialogFieldsEditor, () -> dialogFieldsEditor.getSelection().ifPresent(consumer));
    ScreenRectangles.create().placement(dialogFieldsEditor);
    SwingUtilities.invokeLater(() -> dialogFieldsEditor.setVisible(true));
    return dialogFieldsEditor;
  }

  /** @param parentComponent
   * @param object
   * @param title
   * @return
   * @throws InterruptedException
   * @throws InvocationTargetException */
  @SuppressWarnings("unchecked")
  public static <T> Optional<T> block(Component parentComponent, T object, String title, Runnable... runnables) {
    DialogFieldsEditor dialogFieldsEditor = new DialogFieldsEditor(parentComponent, title, true, object);
    Stream.of(runnables).forEach(dialogFieldsEditor.fieldsEditor()::addUniversalListener);
    dialogFieldsEditor.setLocationRelativeTo(parentComponent);
    ScreenRectangles.create().placement(dialogFieldsEditor);
    try {
      SwingUtilities.invokeAndWait(() -> dialogFieldsEditor.setVisible(true));
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
    return dialogFieldsEditor.getSelection().map(obj -> (T) obj);
  }

  // ---
  private final Object object;
  /** string expression of initial content of object */
  private final String fallback;
  private final PanelFieldsEditor panelFieldsEditor;
  private volatile boolean status = false;

  /** @param parentComponent may be null
   * @param title of dialog window, may be null
   * @param modal
   * @param object non-null
   * @return dialog */
  private DialogFieldsEditor(Component parentComponent, String title, boolean modal, Object object) {
    super(JOptionPane.getFrameForComponent(parentComponent), title, modal);
    this.object = Objects.requireNonNull(object);
    fallback = ObjectProperties.join(object);
    panelFieldsEditor = PanelFieldsEditor.splits(object);
    setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent windowEvent) {
        cancel();
      }
    });
    CtrlW.closes(this);
    // ---
    JPanel jPanel = new JPanel(new BorderLayout());
    jPanel.add(panelFieldsEditor.createJScrollPane(), BorderLayout.CENTER);
    {
      JToolBar jToolBar = new JToolBar();
      jToolBar.setFloatable(false);
      jToolBar.setLayout(new FlowLayout(FlowLayout.RIGHT));
      {
        JButton jButton = new JButton("Done");
        FieldsEditorParam.GLOBAL.minSize(jButton);
        jButton.setToolTipText("close dialog and keep current values");
        jButton.addActionListener(_ -> {
          status = true;
          dispose();
        });
        jToolBar.add(jButton);
      }
      {
        JButton jButton = new JButton("Revert");
        FieldsEditorParam.GLOBAL.minSize(jButton);
        jButton.setToolTipText("revert to initial values");
        jButton.addActionListener(_ -> {
          ObjectProperties.part(object, fallback);
          panelFieldsEditor.updateJComponents();
        });
        jToolBar.add(jButton);
      }
      {
        JButton jButton = new JButton("Cancel");
        FieldsEditorParam.GLOBAL.minSize(jButton);
        jButton.setToolTipText("close dialog and revert to initial values");
        jButton.addActionListener(_ -> cancel());
        jToolBar.add(jButton);
      }
      jPanel.add(BorderLayout.SOUTH, jToolBar);
    }
    // jPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
    setContentPane(jPanel);
    Dimension dimension = getPreferredSize();
    setSize(new Dimension(dimension.width + MARGIN_WIDTH, dimension.height + MARGIN_HEIGHT));
  }

  public FieldsEditor fieldsEditor() {
    return panelFieldsEditor;
  }

  /** function is invoked when (x), or cancel button is pressed */
  private void cancel() {
    ObjectProperties.part(object, fallback);
    dispose();
  }

  /** @return optional that is non-empty with given object only if user has pressed button "Done" */
  public Optional<Object> getSelection() {
    return status //
        ? Optional.of(object)
        : Optional.empty();
  }
}
