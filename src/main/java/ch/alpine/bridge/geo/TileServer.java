// code by jph
package ch.alpine.bridge.geo;

public interface TileServer extends MapUri {
  /** Example for open street maps z max is 19
   * 
   * @return max z level inclusive */
  int z_max();

  TileImageCache tileImageCache();
}
