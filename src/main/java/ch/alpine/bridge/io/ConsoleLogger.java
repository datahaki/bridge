// code by jph
package ch.alpine.bridge.io;

import java.util.function.Consumer;
import java.util.logging.Level;

import ch.alpine.extern.UserName;

public enum ConsoleLogger {
  INFO(Level.INFO, AnsiColor.BLUE),
  SEVERE(Level.SEVERE, AnsiColor.RED),
  //
  ;

  private static final boolean isGitHubCI = UserName.whoami().startsWith("runner");
  private final String bracket;

  private ConsoleLogger(Level level, AnsiColor ansiColor) {
    bracket = " [" + AnsiStyle.BOLD.wrap(ansiColor.wrap(level.getName())) + "] ";
  }

  public void println(Object object) {
    IO.println(bracket + object);
  }

  public void github(Object object) {
    if (isGitHubCI)
      IO.println(bracket + object);
  }

  public static <T> void wrap(Consumer<T> consumer, T value) {
    try {
      consumer.accept(value);
    } catch (Exception exception) {
      SEVERE.println(value + " throws:");
      exception.printStackTrace();
      throw exception;
    }
  }
}
