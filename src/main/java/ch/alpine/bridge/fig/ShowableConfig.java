// code by jph
package ch.alpine.bridge.fig;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.fig.grd.AxisConfig;
import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TilePixels;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;

/** Careful: rectangle width and height have to be greater than 1
 * 
 * @param rectangle for plotting data, axes and other decorations are outside of rectangle
 * @param cbb intervals for x values and y values
 * @param axisConfigX
 * @param axisConfigY */
public record ShowableConfig( //
    Rectangle rectangle, //
    CoordinateBoundingBox cbb, //
    AxisConfig axisConfigX, //
    AxisConfig axisConfigY) {
  public static ShowableConfig empty(Rectangle rectangle) {
    return new ShowableConfig(rectangle, null, null, null);
  }

  /** @param origin with respect to (0,0)
   * @param dimension
   * @return instance with respect to rectangle = ((0,0), dimension) */
  public static ShowableConfig create(TilePixel origin, Dimension dimension) {
    ShowOptions showOptions = new ShowOptions();
    AxisMercator axisMercator = new AxisMercator(origin);
    showOptions.axisOptionsY.axisMap = axisMercator;
    showOptions.axisOptionsY.flags.set(AxisOption.INCR, false);
    CoordinateBoundingBox cbb = TilePixels.cbb_center(origin, dimension);
    return showOptions.config(new Rectangle(new Point(0, 0), dimension), cbb);
  }

  public Point2D model2point(Tensor vector) {
    return new Point2D.Double( //
        axisConfigX.model2pixel(vector.Get(0)), //
        axisConfigY.model2pixel(vector.Get(1)));
  }

  public Optional<Tensor> point2model(Point point) {
    return rectangle.contains(point) //
        ? Optional.of(Tensors.of( //
            axisConfigX.pixel2model(point.x), //
            axisConfigY.pixel2model(point.y)))
        : Optional.empty();
  }

  public Optional<Tensor> point2range(Point point) {
    return rectangle.contains(point) //
        ? Optional.of(Tensors.of( //
            axisConfigX.pixel2range(point.x), //
            axisConfigY.pixel2range(point.y)))
        : Optional.empty();
  }

  /** @return */
  public ShowableConfig pruned() {
    return new ShowableConfig( //
        new Rectangle(0, 0, rectangle.width, rectangle.height), //
        cbb, //
        axisConfigX.pruned(), //
        axisConfigY.pruned());
  }

  public boolean isEmpty() {
    return Objects.isNull(cbb);
  }
}
