// code by jph
package ch.alpine.bridge.midi.get;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.ShortMessage;

import org.junit.jupiter.api.Test;

class ConsoleReceiverTest {
  @Test
  void test() throws InvalidMidiDataException {
    ConsoleReceiver.INSTANCE.send(new ShortMessage(ShortMessage.NOTE_OFF, 0, 64, 0), 1_234);
  }
}
