// code by jph
package ch.alpine.bridge.midi.get;

import java.util.Optional;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiUnavailableException;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.bridge.midi.MidiDevices;

class MidiGetHostTest {
  @ParameterizedTest
  @ValueSource(strings = { "VirMIDI [default]", "eX [hw:0,0,0]", "Gervill" })
  void test(String string) throws MidiUnavailableException, InterruptedException {
    Optional<MidiDevice> optional = MidiDevices.fromName(MidiGetPredicate.INSTANCE, string);
    if (optional.isPresent()) {
      MidiDevice midiDevice = optional.orElseThrow();
      MidiGetHost.INSTANCE.set(midiDevice);
      // ---
      MidiGetHost.INSTANCE.addReceiver(ConsoleReceiver.INSTANCE);
      Thread.sleep(5_000);
      // ---
      MidiGetHost.INSTANCE.set(null);
      System.out.println("reopen");
      MidiGetHost.INSTANCE.set(midiDevice);
      Thread.sleep(5_000);
      MidiGetHost.INSTANCE.set(null);
    }
  }
}
