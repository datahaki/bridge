// code by jph
package ch.alpine.bridge.fig.plt;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.fig.BackgroundPlotMarker;
import ch.alpine.bridge.fig.BarLegend;
import ch.alpine.bridge.fig.BarLegendPlot;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.math.Meshgrid;
import ch.alpine.bridge.math.SI;
import ch.alpine.extern.Cache;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Rescale;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.CoordinateBounds;
import ch.alpine.tensor.qty.Timing;
import ch.alpine.tensor.sca.Clip;

/** respects
 * {@link PlotOption#STRICT}
 * {@link PlotOption#SEQUENTIAL}
 * 
 * inspired by
 * <a href="https://reference.wolfram.com/language/ref/DensityPlot.html">DensityPlot</a> */
public class DensityPlot extends BarLegendPlot implements BackgroundPlotMarker {
  /** 25[Hz] refresh rate */
  private static final Scalar RENDER_TIME_TARGET_DEFAULT = SI.SECONDS.equipWithUnit(0.04);

  /** @param sbo
   * @param cbb
   * @return */
  public static DensityPlot of(ScalarBinaryOperator sbo, CoordinateBoundingBox cbb) {
    return of(sbo, cbb, ColorDataGradients.DENSITY);
  }

  /** @param sbo
   * @param cbb
   * @param colorDataGradient
   * @return */
  public static DensityPlot of(ScalarBinaryOperator sbo, CoordinateBoundingBox cbb, ScalarTensorFunction colorDataGradient) {
    return new DensityPlot(sbo, cbb, colorDataGradient);
  }

  /** non-evaluating
   * 
   * @param matrix
   * @param cbb
   * @param colorDataGradient
   * @return */
  public static Showable of(Tensor matrix, CoordinateBoundingBox cbb, ScalarTensorFunction colorDataGradient) {
    return ArrayPlot.of(matrix, cbb, colorDataGradient, false);
  }

  // ---
  private record Inner(BufferedImage bufferedImage, Clip clip) {
  }

  private final Cache<Meshgrid, Inner> cache = Cache.of(this::recompute, 1);
  private final ScalarBinaryOperator sbo;
  private final ScalarTensorFunction colorDataGradient;
  // ---
  private Clip inner_clip = null;
  private Scalar renderTimeTarget = RENDER_TIME_TARGET_DEFAULT;
  /** pixel per second */
  private Scalar pixel_per_s;

  private DensityPlot(ScalarBinaryOperator sbo, CoordinateBoundingBox cbb, ScalarTensorFunction colorDataGradient) {
    super(cbb);
    this.sbo = Objects.requireNonNull(sbo);
    this.colorDataGradient = Objects.requireNonNull(colorDataGradient);
    setPlotPoints(400);
  }

  @Override // from Showable
  public void render(ShowableConfig showableConfig, Graphics2D graphics) {
    CoordinateBoundingBox view_cbb = showableConfig.cbb();
    Optional<CoordinateBoundingBox> optional = flags.contains(PlotOption.STRICT) //
        ? CoordinateBounds.optionalIntersection(cbb, view_cbb)
        : Optional.of(view_cbb);
    if (optional.isPresent()) {
      CoordinateBoundingBox comp_cbb = optional.orElseThrow();
      Point2D ul = showableConfig.model2point(Tensors.of( //
          comp_cbb.clip(0).min(), //
          comp_cbb.clip(1).max()));
      Point2D dr = showableConfig.model2point(Tensors.of( //
          comp_cbb.clip(0).max(), //
          comp_cbb.clip(1).min()));
      int width = (int) Math.floor(dr.getX() - ul.getX()) + 1;
      int height = (int) Math.floor(dr.getY() - ul.getY()) + 1;
      if (0 < width && 0 < height) {
        Meshgrid meshgrid = Meshgrid.of( //
            comp_cbb, //
            AwtUtil.aspect(renderTimeTarget.multiply(pixel_per_s), width, height));
        ImageResize imageResize = isDiscrete() //
            ? ImageResize.DEGREE_0
            : ImageResize.DEGREE_1;
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, imageResize.interpolationHint());
        graphics.drawImage( //
            cache.apply(meshgrid).bufferedImage, //
            (int) ul.getX(), //
            (int) ul.getY(), //
            width, //
            height, //
            null);
        // debug info
        graphics.setColor(new Color(128, 128, 128, 128));
        graphics.drawString("" + meshgrid.width() + " " + meshgrid.height(), //
            (int) ul.getX(), //
            (int) ul.getY() + 12); // magic const dep on fontsize
      }
    }
  }

  private Inner recompute(Meshgrid meshgrid) {
    Timing timing = Timing.started();
    Inner inner = compute(meshgrid);
    Scalar toctic = timing.seconds();
    pixel_per_s = RealScalar.of(meshgrid.pixelCount()).divide(toctic);
    inner_clip = inner.clip;
    return inner;
  }

  private Inner compute(Meshgrid meshgrid) {
    // TODO control whether to rescale differently, but how?
    boolean parallel = !flags.contains(PlotOption.SEQUENTIAL);
    if (isDiscrete()) {
      Tensor tensor = meshgrid.image(parallel, sbo);
      BufferedImage bufferedImage = ImageFormat.of(tensor.maps(colorDataGradient));
      return new Inner(bufferedImage, null);
    }
    Rescale rescale = new Rescale(meshgrid.image(parallel, sbo));
    BufferedImage bufferedImage = ImageFormat.of(rescale.result().maps(colorDataGradient));
    return new Inner(bufferedImage, rescale.clip());
  }

  private boolean isDiscrete() {
    return colorDataGradient instanceof ColorDataIndexed;
  }

  @Override
  protected BarLegend barLegend() {
    return Objects.nonNull(inner_clip) //
        ? new BarLegend(inner_clip, colorDataGradient)
        : null;
  }

  /** Hint:
   * use this function to set the initial resolution
   * for a computation heavy evaluation operator.
   * when the user zooms in, the resolution automatically
   * adapts to meet the real time target
   * 
   * @param resolution positive */
  public void setPlotPoints(int resolution) {
    Scalar r = RealScalar.of(Math.max(1, resolution));
    pixel_per_s = r.multiply(r).divide(renderTimeTarget);
    cache.clear();
  }

  public void setRenderTimeTarget(Scalar renderTimeTarget) {
    this.renderTimeTarget = SI.SECONDS.unitConvert(renderTimeTarget);
  }
}
