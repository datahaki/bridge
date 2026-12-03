// code by jph
package ch.alpine.bridge.demo.fig;

import java.awt.Container;
import java.awt.Dimension;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JTextArea;

import ch.alpine.bridge.fig.Rasterize;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.ext.HomeDirectory;

/** referenced in README.md */
@ReflectionMarker
class ShowcaseReadme implements ManipulateProvider {
  public Integer width = 480;
  public Integer height = 240;
  public transient Fuse export = Fuse.init();

  static void main() {
    new ShowcaseReadme().runStandalone();
  }

  @Override
  public Container getContainer() {
    Path folder = HomeDirectory.Pictures.resolve("Showcase");
    if (export.getAndClear())
      try {
        Files.createDirectories(folder);
        Showcases[] set = new Showcases[] { //
            Showcases.ReImPlot0, //
            Showcases.SpectrogramLin, //
            Showcases.Cepstrogram0Re, //
            Showcases.GeoGraphics, //
            Showcases.VectorPlot2, //
            Showcases.Relief2, //
            Showcases.TruncatedDistribution0, //
            Showcases.DensityJulia, //
            Showcases.MatrixPlot1 };
        Dimension dimension = new Dimension(width, height);
        for (Showcases showDemos : set) {
          Show show = showDemos.getShow();
          new Rasterize(show, dimension).export(folder.resolve(showDemos.name() + ".png"));
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    return new JTextArea("export to\n" + folder);
  }
}
