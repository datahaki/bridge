// code by jph
package ch.alpine.bridge.geo;

import java.awt.Point;
import java.io.Serializable;
import java.util.Optional;

import ch.alpine.bridge.math.IntQuotientRemainder;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.extern.Integers;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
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
  public static final CoordinateBoundingBox CBB = CoordinateBoundingBox.of(Clips.absolute(Pi.VALUE), LAT_DOMAIN);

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
   * @return empty if lat is outside range */
  public static Optional<TilePixel> from(int z, int wid, Scalar lon, Scalar lat) {
    Integers.requirePositiveOrZero(z);
    lat = UnitSystem.SI().apply(lat);
    if (LAT_DOMAIN.isInside(lat)) {
      int base = 1 << z;
      Scalar factor = RealScalar.of(base * wid);
      lon = UnitSystem.SI().apply(lon);
      // TODO handle lon outside [-pi, pi] range, either mod, or return empty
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
   * @return empty if lat is outside range */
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
  long _2_absX_1() {
    long absX = absX();
    return absX + absX + 1;
  }

  /** @return */
  long _2_absY_1() {
    long absY = absY();
    return absY + absY + 1;
  }

  /** @param dx pixel level
   * @param dy pixel level
   * @return */
  public TilePixel shiftCyclic(long dx, long dy) {
    int z = tile.z();
    long mod = (1 << z) * wid;
    long nx = Math.floorMod(absX() + dx, mod);
    long ny = Math.floorMod(absY() + dy, mod);
    return of(z, wid, nx, ny);
  }

  private static final Fuse FUSE = new Fuse(true);

  public TilePixel shiftClip(long dx, long dy) {
    int z = tile.z();
    long max = (1 << z) * wid - 1;
    long nx = Math.clamp(absX() + dx, 0, max);
    long ny = Math.clamp(absY() + dy, 0, max);
    long ex = absX() + dx - nx;
    long ey = absY() + dy - ny;
    if (ex != 0 || ey != 0)
      if (FUSE.getAndClear()) {
        IO.println(this);
        IO.println(ex + " " + ey);
        new RuntimeException().printStackTrace();
      }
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

  /** @return tile coordinate at coarser zoom level above current
   * that represents the same pixel on the map and thus one can
   * be drawn on top of each other in alignment */
  public Optional<TilePixel> zoomOut() {
    if (0 < tile.z()) {
      int x = Math.floorDiv(tile.x(), 2);
      int y = Math.floorDiv(tile.y(), 2);
      return Optional.of(new TilePixel( //
          new Tile(tile.z() - 1, x, y), //
          wid + wid, //
          Math.floorMod(tile.x(), 2) == 0 ? pix : pix + wid, //
          Math.floorMod(tile.y(), 2) == 0 ? piy : piy + wid));
    }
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

  /** function is not yet used
   * 
   * @return lon_lat cbb of single pixel */
  public CoordinateBoundingBox cbb() {
    Tensor min = new TilePixel(tile, wid, pix, piy + 1).lon_lat();
    Tensor max = new TilePixel(tile, wid, pix + 1, piy).lon_lat();
    return CoordinateBoundingBox.of( //
        Clips.interval(min.Get(0), max.Get(0)), //
        Clips.interval(min.Get(1), max.Get(1)));
  }

  /** @param tilePixel
   * @return */
  public Point offsetTo(TilePixel tilePixel) {
    return new Point( //
        (int) (tilePixel.absX() - absX()), //
        (int) (tilePixel.absY() - absY()));
  }

  /** @return z level that accounts for wid */
  public Scalar fractionalResolution() {
    return Rational.of((tile.z() << 8) + wid - 256, 256);
  }

  /** @param pix
   * @param piy
   * @return this tile pixel except with pix, piy as provided */
  public TilePixel hijack(int pix, int piy) {
    return new TilePixel(tile, wid, pix, piy);
  }
}
