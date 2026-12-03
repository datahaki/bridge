// code by jph
package ch.alpine.bridge.geo;

import java.awt.Point;
import java.awt.Rectangle;
import java.io.Serializable;
import java.util.Optional;

import ch.alpine.bridge.math.IntQuotientRemainder;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.ext.Integers;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.qty.UnitSystem;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Floor;
import ch.alpine.tensor.sca.tri.ArcTan;
import ch.alpine.tensor.sca.tri.ArcTanh;
import ch.alpine.tensor.sca.tri.Sin;
import ch.alpine.tensor.sca.tri.Sinh;

/** address combination of tile and pixel on that tile
 * 
 * @param tile
 * @param wid
 * @param pix between 0 and (wid-1)
 * @param piy between 0 and (wid-1) */
public record TilePixel(Tile tile, int wid, int pix, int piy) implements Serializable {
  /** value of latitude outside of this domain cannot be mapped
   * meaningfully to a tile pixel coordinate */
  // this value is min max at level z = 19 pixel center
  public static final Clip LAT_DOMAIN = Clips.absolute(1.4844222277261137);
  // ArcTan.FUNCTION.apply(Sinh.FUNCTION.apply(Pi.VALUE))

  /** function decomposes pixel in world map
   * to tile and pixel on that tile address
   * 
   * @param z
   * @param wid
   * @param nx
   * @param ny
   * @return */
  public static TilePixel of(int z, int wid, long nx, long ny) {
    IntQuotientRemainder iqrx = IntQuotientRemainder.from(nx, wid);
    IntQuotientRemainder iqry = IntQuotientRemainder.from(ny, wid);
    Tile tile = new Tile(z, iqrx.div(), iqry.div());
    return new TilePixel(tile, wid, iqrx.rem(), iqry.rem());
  }

  /** formula taken from gemini
   * 
   * @param z
   * @param wid
   * @param lon
   * @param lat
   * @return */
  public static Optional<TilePixel> from(int z, int wid, Scalar lon, Scalar lat) {
    Integers.requirePositiveOrZero(z);
    lat = UnitSystem.SI().apply(lat);
    if (LAT_DOMAIN.isInside(lat)) {
      int base = 1 << z;
      Scalar factor = RealScalar.of(base * wid);
      lon = UnitSystem.SI().apply(lon);
      Scalar nx = lon.add(Pi.VALUE).divide(Pi.TWO).multiply(factor);
      Scalar ny = Rational.HALF.subtract(ArcTanh.FUNCTION.apply(Sin.FUNCTION.apply(lat)).divide(Pi.TWO)) //
          .multiply(factor);
      return Optional.of(TilePixel.of(z, wid, Floor.longValueExact(nx), Floor.longValueExact(ny)));
    }
    return Optional.empty();
  }

  /** @param z
   * @param wid
   * @param lon_lat for instance {-0.762800[deg], 38.343373[deg]}
   * @return */
  public static Optional<TilePixel> from(int z, int wid, Tensor lon_lat) {
    return from(z, wid, lon_lat.Get(0), lon_lat.Get(1));
  }

  /** @param lon_lat for instance {-0.762800[deg], 38.343373[deg]}
   * @return */
  Optional<TilePixel> from(Tensor lon_lat) {
    return from(tile.z(), wid, lon_lat);
  }

  /** @param lon_lat for instance {-0.762800[deg], 38.343373[deg]}
   * @return */
  public Optional<TilePixel> from(Scalar lon, Scalar lat) {
    return from(tile.z(), wid, lon, lat);
  }

  /** @return */
  public long absX() {
    return tile.x() * wid + pix;
  }

  /** @return */
  public long absY() {
    return tile.y() * wid + piy;
  }

  /** @return */
  public long _2_absX_1() {
    long absX = absX();
    return absX + absX + 1;
  }

  /** @return */
  public long _2_absY_1() {
    long absY = absY();
    return absY + absY + 1;
  }

  /** @param dx pixel level
   * @param dy pixel level
   * @return */
  public TilePixel shift(long dx, long dy) {
    int z = tile.z();
    long base = (1 << z) * wid;
    long nx = Math.floorMod(absX() + dx, base);
    long ny = Math.floorMod(absY() + dy, base);
    return of(z, wid, nx, ny);
  }

  /** @param wid_delta increment of width, or decrement when negative
   * @return */
  public Optional<TilePixel> widIncr(final int wid_delta, int z_max) {
    Tensor lon_lat = lon_lat_center();
    IntQuotientRemainder iqr = IntQuotientRemainder.from(wid + wid_delta, 256);
    int z = tile.z() + iqr.div() - 1;
    if (0 <= z && z <= z_max)
      return from(z, 256 + iqr.rem(), lon_lat);
    if (z == -1 && 0 < iqr.rem())
      return from(0, iqr.rem(), lon_lat);
    return Optional.empty();
  }

  /** @return lon lat in pixel center */
  public Tensor lon_lat_center() {
    int z = tile().z();
    int ymax = (1 << z) * wid;
    Scalar ang = Rational.of(ymax - _2_absY_1(), ymax).multiply(Pi.VALUE);
    return Tensors.of( //
        Rational.of(_2_absX_1() - ymax, ymax).multiply(Pi.VALUE), //
        ArcTan.FUNCTION.apply(Sinh.FUNCTION.apply(ang)));
  }

  public Scalar lat_center() {
    int z = tile().z();
    int ymax = (1 << z) * wid;
    Scalar ang = Rational.of(ymax - _2_absY_1(), ymax).multiply(Pi.VALUE);
    return ArcTan.FUNCTION.apply(Sinh.FUNCTION.apply(ang));
  }

  /** formula adapted from gemini
   * use to compute cover of Tile
   * 
   * @return {lon, lat} in radians */
  Tensor lon_lat() {
    int z = tile().z();
    int ymax = (1 << z) * wid;
    Scalar ang = Rational.of(ymax - absY() * 2, ymax).multiply(Pi.VALUE);
    return Tensors.of( //
        Rational.of(absX() * 2 - ymax, ymax).multiply(Pi.VALUE), //
        ArcTan.FUNCTION.apply(Sinh.FUNCTION.apply(ang)));
  }

  /** @return */
  public CoordinateBoundingBox cbb() {
    Tensor min = new TilePixel(tile, wid, pix, piy + 1).lon_lat();
    Tensor max = new TilePixel(tile, wid, pix + 1, piy).lon_lat();
    return CoordinateBoundingBox.of( //
        Clips.interval(min.Get(0), max.Get(0)), //
        Clips.interval(min.Get(1), max.Get(1)));
  }

  public Point offsetTo(TilePixel tilePixel) {
    return new Point( //
        (int) (tilePixel.absX() - absX()), //
        (int) (tilePixel.absY() - absY()));
  }

  public Scalar fractionalResolution() {
    return RealScalar.of(tile.z()).add(Rational.of(wid - 256, 256));
  }

  private static final ScalarUnaryOperator TO_DEGREE = SI.DEGREES.unitConvert();

  public CoordinateBoundingBox cbb_center(Rectangle rectangle) {
    Point p00 = new Point(rectangle.x, rectangle.y + rectangle.height - 1);
    Point p11 = new Point(rectangle.x + rectangle.width - 1, rectangle.y);
    Tensor min = shift(p00.x, p00.y).lon_lat_center().maps(TO_DEGREE);
    Tensor max = shift(p11.x, p11.y).lon_lat_center().maps(TO_DEGREE);
    return CoordinateBoundingBox.of( //
        Clips.interval(min.Get(0), max.Get(0)), //
        Clips.interval(min.Get(1), max.Get(1)));
  }
}
