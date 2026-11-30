// code by jph
package ch.alpine.bridge.fig.grd;

import java.io.Serializable;

import ch.alpine.bridge.cal.DateTimeFocus;
import ch.alpine.bridge.cal.ISO8601DateTimeFocus;
import ch.alpine.bridge.util.FlagSet;
import ch.alpine.tensor.sca.Clip;

public class AxisOptions implements Serializable {
  // TODO axisMap here is circular... probably should be member of ShowOptions as axisMapX and axisMapY
  public AxisMap axisMap = AxisMaps.LIN;
  public DateTimeFocus dateTimeFocus = ISO8601DateTimeFocus.INSTANCE;
  public final FlagSet<AxisOption> flags = FlagSet.allOf(AxisOption.class);

  /** @param flip whether pixel increment aligns with model increment
   * @param ofs
   * @param length
   * @param clip
   * @return */
  public AxisConfig config(boolean flip, int ofs, int length, Clip clip) {
    return AxisConfig.create(ofs, length, axisMap, clip, flip ^ flags.contains(AxisOption.INCR));
  }
}
