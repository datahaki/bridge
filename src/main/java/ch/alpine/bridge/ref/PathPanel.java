// code by gemini
package ch.alpine.bridge.ref;

import java.awt.BorderLayout;
import java.nio.file.Path;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileFilter;

class PathPanel extends StringPanel {
  private final JPanel jPanel = new JPanel(new BorderLayout());
  private final JButton jButton = new JButton(BUTTON_SEEK);

  /** @param fieldWrap
   * @param _path initially
   * @param fileFilters */
  public PathPanel(FieldWrap fieldWrap, Path _path, List<FileFilter> fileFilters) {
    super(fieldWrap, _path);
    jButton.addActionListener(_ -> {
      JFileChooser jFileChooser = new JFileChooser();
      fileFilters.forEach(jFileChooser::addChoosableFileFilter);
      if (!fileFilters.isEmpty())
        jFileChooser.setFileFilter(fileFilters.getFirst());
      String text = getText();
      if (!text.isBlank())
        jFileChooser.setSelectedFile(Path.of(text).toFile());
      jFileChooser.setApproveButtonText("Done");
      jFileChooser.setApproveButtonToolTipText("Select file");
      jFileChooser.setDialogTitle("File selection");
      jFileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
      if (jFileChooser.showOpenDialog(jButton) == JFileChooser.APPROVE_OPTION) {
        String string = fieldWrap.toString(jFileChooser.getSelectedFile().toPath());
        setText(string);
        indicateGui();
        nofifyIfValid(string);
      }
    });
    jPanel.add(getTextFieldComponent(), BorderLayout.CENTER);
    jPanel.add(jButton, BorderLayout.EAST);
  }

  @Override // from FieldPanel
  public JComponent getJComponent() {
    return jPanel;
  }
}
