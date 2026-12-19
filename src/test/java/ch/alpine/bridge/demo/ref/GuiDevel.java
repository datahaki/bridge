// code by jph
package ch.alpine.bridge.demo.ref;

import java.awt.Color;
import java.awt.Font;
import java.nio.file.Path;
import java.time.LocalDate;

import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.bridge.util.Text;
import ch.alpine.extern.HomeDirectory;
import ch.alpine.tensor.mat.re.Pivots;

@ReflectionMarker
class GuiDevel {
  @ReflectionMarker
  static class NestA {
    public Color text = Color.RED;
    public final NestB nestB = new NestB();
  }

  @ReflectionMarker
  static class NestB {
    public String string = "abc";
    public Pivots pivot = Pivots.ARGMAX_ABS;
  }

  public Font font = new Font(Font.DIALOG, Font.PLAIN, 12);
  @FieldClip(min = "-100", max = "200")
  @FieldSlider(showValue = true, showRange = true)
  public Integer integer = 123;
  public LocalDate localDate = LocalDate.now();
  public Path path = HomeDirectory.Database.resolve("some");
  public final NestA nestA = new NestA();
  public Boolean binary = false;
  public transient Fuse fuse = Fuse.init();
  public Text test = new Text("multiline\ntext");
}
