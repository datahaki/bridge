// code by jph
package ch.alpine.bridge.fig.plt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.bridge.fig.Rasterize;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowOptions;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.UniformDistribution;
import ch.alpine.tensor.sca.Clips;

class ImagePlotTest {
  @TempDir
  Path tempDir;

  @Test
  void testResolution() throws IOException {
    // the test exists to check whether the image size is constrained by 2^15-1
    // and finds that the image size may exceed that
    Tensor raw = RandomVariate.of(UniformDistribution.unit(), 2, Short.MAX_VALUE);
    BufferedImage bufferedImage = ImageFormat.of(raw.maps(ColorDataGradients.TEMPERATURE_WEATHER));
    Show show = new Show();
    show.add(ImagePlot.of(bufferedImage, CoordinateBoundingBox.of(Clips.unit(), Clips.unit())));
    new Rasterize(show, new Dimension(1000, 300)).export(tempDir.resolve("file.png"));
  }

  private static BufferedImage twoToneVertical(Color topColor, Color bottomColor, int width, int height) {
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2d = image.createGraphics();
    g2d.setColor(topColor);
    g2d.fillRect(0, 0, width, height / 2);
    g2d.setColor(bottomColor);
    g2d.fillRect(0, height / 2, width, height / 2);
    g2d.dispose();
    return image;
  }
  // private static ShowableConfig createConfig(Rectangle rectangle, CoordinateBoundingBox cbb) {
  // AxisConfig axisConfigX = new AxisConfig();
  // axisConfigX.setRange(cbb.clip(0).min().number().doubleValue(), cbb.clip(0).max().number().doubleValue());
  // axisConfigX.setPixels(rectangle.x, rectangle.x + rectangle.width);
  // AxisConfig axisConfigY = new AxisConfig();
  // axisConfigY.setRange(cbb.clip(1).min().number().doubleValue(), cbb.clip(1).max().number().doubleValue());
  // axisConfigY.setPixels(rectangle.y + rectangle.height, rectangle.y);
  // return new ShowableConfig(rectangle, cbb, axisConfigX, axisConfigY);
  // }

  @Test
  void testBoundsAndAspectRatio() {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.interval(-5, 15), Clips.interval(0, 20));
    BufferedImage image = twoToneVertical(Color.GREEN, Color.YELLOW, 10, 10);
    ImagePlot plot = ImagePlot.of(image, ImageResize.DEGREE_0, cbb, null, true, RealScalar.of(2));
    assertEquals(plot.fullPlotRange().orElseThrow(), cbb);
    assertEquals(plot.aspectRatioHint().orElseThrow(), RealScalar.of(2));
  }

  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void testAxisOptionAndRenderOrientation(boolean flipY) {
    BufferedImage image = twoToneVertical(Color.RED, Color.BLUE, 16, 16);
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.interval(0, 10), Clips.interval(0, 10));
    ImagePlot plot = ImagePlot.of(image, ImageResize.DEGREE_0, cbb, flipY, RealScalar.ONE);
    ShowOptions options = new ShowOptions();
    options.axisOptionsY.flags.set(AxisOption.INCR, true);
    plot.modifyOptions(options);
    assertEquals(!flipY, options.axisOptionsY.flags.contains(AxisOption.INCR));
    int size = 100;
    Rectangle rectangle = new Rectangle(10, 10, size - 20, size - 20);
    BufferedImage target = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    // ShowableConfig config = createConfig(rectangle, cbb);
    // Graphics2D g2d = target.createGraphics();
    // plot.render(config, g2d);
    // g2d.dispose();
    // assertTrue(target.getRGB(rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 4) != 0);
    // assertTrue(target.getRGB(rectangle.x + rectangle.width / 2, rectangle.y + 3 * rectangle.height / 4) != 0);
  }
}
