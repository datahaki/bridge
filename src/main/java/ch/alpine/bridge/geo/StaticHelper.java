// code by jph
package ch.alpine.bridge.geo;

import java.awt.Point;
import java.awt.Rectangle;

import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;

enum StaticHelper {
  ;
  private static final ScalarUnaryOperator TO_DEGREE = SI.DEGREES.unitConvert();

  public static CoordinateBoundingBox cbb_center(TilePixel tilePixel, Rectangle rectangle) {
    Point p00 = new Point(rectangle.x, rectangle.y + rectangle.height - 1);
    Point p11 = new Point(rectangle.x + rectangle.width - 1, rectangle.y);
    Tensor min = tilePixel.shift(p00.x, p00.y).lon_lat_center().maps(TO_DEGREE);
    Tensor max = tilePixel.shift(p11.x, p11.y).lon_lat_center().maps(TO_DEGREE);
    return CoordinateBoundingBox.of( //
        Clips.interval(min.Get(0), max.Get(0)), //
        Clips.interval(min.Get(1), max.Get(1)));
  }
}
