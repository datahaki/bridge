// code by gemini
package ch.alpine.bridge.geo;

import java.awt.Rectangle;
import java.util.Optional;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;

public record TileFit(CoordinateBoundingBox cbb, TilePixel tilePixel) {
  ;
  /** Computes the world {@link TilePixel} anchored at the top-left corner
   * {@code (0, 0)} of {@code rectangle} so that {@code cbb} is centered inside
   * {@code rectangle} with tile width {@code wid} in {@code [256, 512]}.
   *
   * <p>To place the northwest corner {@code (minLon, maxLat)} at pixel offset
   * {@code (marginX, marginY)} inside {@code rectangle}, the viewport top-left
   * corresponds to {@code nw.shift(-marginX, -marginY)}.
   *
   * @param rectangle target drawing area in pixels
   * @param cbb geographic bounding box ({@code clip(0)} = longitude, {@code clip(1)} = latitude)
   * @return viewport top-left {@link TilePixel}, or empty if outside {@link TilePixel#LAT_DOMAIN} */
  public static Optional<TileFit> fitBoundingBox(Rectangle rectangle, CoordinateBoundingBox cbb) {
    final Clip lonClip = cbb.clip(0);
    final Clip latClip = cbb.clip(1);
    final Scalar minLon = lonClip.min();
    final Scalar maxLon = lonClip.max();
    final Scalar minLat = latClip.min();
    final Scalar maxLat = latClip.max();
    int bestZ = 0;
    int bestWid = 256;
    long bestSpanX256 = 0L;
    long bestSpanY256 = 0L;
    boolean found = false;
    for (int z = 0; z < 19; ++z) {
      Optional<TilePixel> nw256 = TilePixel.from(z, 256, minLon, maxLat);
      Optional<TilePixel> se256 = TilePixel.from(z, 256, maxLon, minLat);
      if (nw256.isEmpty() || se256.isEmpty())
        break;
      TilePixel northWest = nw256.orElseThrow();
      TilePixel southEast = se256.orElseThrow();
      long spanX256 = Math.abs(southEast.absX() - northWest.absX());
      long spanY256 = Math.abs(southEast.absY() - northWest.absY());
      double fittedWid = 512.0;
      if (spanX256 > 0L && spanY256 > 0L) {
        fittedWid = Math.min(512.0, Math.min((rectangle.width * 256.0) / spanX256, (rectangle.height * 256.0) / spanY256));
      } else if (spanX256 > 0L) {
        fittedWid = Math.min(512.0, (rectangle.width * 256.0) / spanX256);
      } else if (spanY256 > 0L) {
        fittedWid = Math.min(512.0, (rectangle.height * 256.0) / spanY256);
      }
      if (fittedWid < 256.0 && z > 0)
        break;
      bestZ = z;
      bestWid = Math.max(256, Math.min(512, (int) Math.floor(fittedWid)));
      bestSpanX256 = spanX256;
      bestSpanY256 = spanY256;
      found = true;
    }
    if (found) {
      double spanX = (bestSpanX256 * bestWid) / 256.0;
      double spanY = (bestSpanY256 * bestWid) / 256.0;
      long marginX = Math.round((rectangle.width - spanX) * 0.5);
      long marginY = Math.round((rectangle.height - spanY) * 0.5);
      return TilePixel.from(bestZ, bestWid, minLon, maxLat) //
          .map(nw -> nw.shiftClip(-marginX, -marginY)) //
          .map(nw -> new TileFit(TilePixels.cbb_center(nw.shiftClip(-rectangle.x, -rectangle.y), rectangle), nw));
    }
    return Optional.empty();
  }
}
