// code by jph
package ch.alpine.bridge.fig;

public enum Shows {
  ;
  public static Show undecorated(Show show) {
    show.showOptions.flags.clear();
    show.showOptions.axisOptionsX.flags.clear();
    show.showOptions.axisOptionsY.flags.clear();
    return show;
  }
}
