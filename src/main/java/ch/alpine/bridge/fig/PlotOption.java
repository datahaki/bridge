// code by jph
package ch.alpine.bridge.fig;

/** every option is deselected by default */
public enum PlotOption {
  /** fill primitive */
  FILL,
  /** evaluation of functions restricted to initial domain */
  STRICT,
  /** line vs closed polygon */
  CLOSE,
  /** for BarChart */
  STACKED,
  /** do not show {@link BarLegend} */
  HIDE_BAR,
  /** used for offscreen rendering to not disturb more
   * important processes */
  SEQUENTIAL,
  /** whether to expand CBB if area of data is 0
   * (for instance horizontal line) */
  // CBB_EXPAND,
}
