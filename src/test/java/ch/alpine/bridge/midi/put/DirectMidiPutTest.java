// code by jph
package ch.alpine.bridge.midi.put;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.InputStream;
import java.util.Optional;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.ShortMessage;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.extern.ResourceData;
import ch.alpine.extern.UserName;

class DirectMidiPutTest {
  @ParameterizedTest
  @ValueSource(strings = { "VirMIDI [default]", "eX [hw:0,0,0]", "Gervill" })
  void testEx(String midiname) throws Exception {
    assumeTrue(UserName.is("datahaki"));
    Optional<MidiDevice> optional = MidiDevices.fromName(MidiPutPredicate.INSTANCE, midiname);
    if (optional.isPresent()) {
      MidiDevice midiDevice = optional.orElseThrow();
      try (MidiPut midiPut = DirectMidiPut.of(midiDevice)) {
        midiPut.sendMessage(new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 80), -1);
        Thread.sleep(500);
        midiPut.sendMessage(new ShortMessage(ShortMessage.NOTE_OFF, 0, 64, 0), -1);
        Thread.sleep(500);
        try (InputStream inputStream = ResourceData.inputStream("ch/alpine/bridge/midi/bwv1086.mid")) {
          midiPut.startSequence(MidiSystem.getSequence(inputStream));
        }
        assertTrue(midiPut.isRunning());
        Thread.sleep(3_000);
        long tickPosition = midiPut.getTickPosition();
        assertTrue(100 < tickPosition);
        midiPut.stopSequencers();
        Thread.sleep(1_000);
        midiPut.sendMessage(new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 80), -1);
        Thread.sleep(1_000);
        midiPut.sendMessage(new ShortMessage(ShortMessage.NOTE_OFF, 0, 64, 0), -1);
      }
    }
  }
}
