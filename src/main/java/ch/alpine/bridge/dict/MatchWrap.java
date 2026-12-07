// code by jph
package ch.alpine.bridge.dict;

import java.util.regex.Matcher;

public interface MatchWrap {
  void handle(Matcher matcher);

  void handle(int beg, int end);
}
