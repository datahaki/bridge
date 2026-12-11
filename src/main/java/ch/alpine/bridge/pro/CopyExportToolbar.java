// code by jph
package ch.alpine.bridge.pro;

import java.awt.Container;
import java.awt.FlowLayout;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JToolBar;

import ch.alpine.bridge.awt.OffscreenRender;
import ch.alpine.bridge.io.ImageClipboard;
import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.qty.DateTime;

public enum CopyExportToolbar {
  ;
  /** @param container
   * @return toolbar with buttons for "copy" and "export" */
  public static JToolBar of(Container container) {
    JToolBar jToolBar = new JToolBar();
    jToolBar.setLayout(new FlowLayout(FlowLayout.LEFT));
    jToolBar.setFloatable(false);
    {
      JButton jButton = new JButton("copy");
      jButton.addActionListener(_ -> ImageClipboard.copy(OffscreenRender.of(container)));
      jToolBar.add(jButton);
    }
    final String titleClass;
    {
      List<String> stack = stack();
      if (stack.isEmpty()) {
        titleClass = "fig";
      } else {
        String string = stack.getFirst();
        int index = string.lastIndexOf('.');
        if (0 < index)
          string = string.substring(index + 1);
        titleClass = string;
      }
    }
    {
      JButton jButton = new JButton("export");
      Path folder = HomeDirectory.Pictures.resolve("Windows");
      jButton.setToolTipText(folder.resolve(titleClass).toString());
      jButton.addActionListener(_ -> {
        try {
          Files.createDirectories(folder);
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
        DateTime dateTime = DateTime.of(LocalDate.now(), LocalTime.now().withNano(0));
        String title = FriendlyFormat.sanitize(titleClass + "_" + dateTime);
        Path path = folder.resolve(title + ".png");
        try (OutputStream outputStream = Files.newOutputStream(path)) {
          ImageIO.write(OffscreenRender.of(container), "png", outputStream);
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      });
      jToolBar.add(jButton);
    }
    return jToolBar;
  }

  private static List<String> stack() {
    String packageName = CopyExportToolbar.class.getPackageName();
    List<String> list = new LinkedList<>();
    StackWalker.getInstance() // this is not a Stream!
        .forEach(stackFrame -> {
          if (!stackFrame.getClassName().startsWith(packageName))
            list.add(stackFrame.getClassName());
        });
    return list;
  }
}
