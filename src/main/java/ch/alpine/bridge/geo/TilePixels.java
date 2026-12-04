// code by jph
package ch.alpine.bridge.geo;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;

public enum TilePixels {
  ;
  private static final ScalarUnaryOperator TO_DEGREE = SI.DEGREES.unitConvert();

  public static CoordinateBoundingBox cbb_center(TilePixel tilePixel, Rectangle rectangle) {
    return cbb_center(tilePixel.shiftClip(rectangle.x, rectangle.y), rectangle.getSize());
  }

  public static CoordinateBoundingBox cbb_center(TilePixel tilePixel, Dimension dimension) {
    Point p00 = new Point(0, dimension.height - 1);
    Point p11 = new Point(dimension.width - 1, 0);
    Tensor min = tilePixel.shiftClip(p00.x, p00.y).lon_lat_center().maps(TO_DEGREE);
    Tensor max = tilePixel.shiftClip(p11.x, p11.y).lon_lat_center().maps(TO_DEGREE);
    return CoordinateBoundingBox.of( //
        Clips.interval(min.Get(0), max.Get(0)), //
        Clips.interval(min.Get(1), max.Get(1)));
  }
}
