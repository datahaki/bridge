// code by jph
package ch.alpine.bridge.midi.put.rmi;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.ShortMessage;

import org.junit.jupiter.api.Test;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.put.DirectMidiPut;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.tensor.Unprotect;

class RemoteMidiPutServerTest {
  @Test
  void test() throws Exception {
    RemoteMidiPutSingleton.INSTANCE.name();
    Optional<MidiDevice> optional = MidiDevices.fromName(MidiPutPredicate.INSTANCE, "Gervill");
    MidiDevice midiDevice = optional.orElseThrow();
    // try (MidiPut midiPut = ) {
    try (RemoteMidiPutServer remoteMidiPutServer = new RemoteMidiPutServer(DirectMidiPut.of(midiDevice))) {
      ShortMessage shortMessage = new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 80);
      remoteMidiPutServer.remote_sendMessageBytes(shortMessage.getMessage(), -1);
      Thread.sleep(1000);
    }
  }

  @Test
  void test2() throws Exception {
    RemoteMidiPutSingleton.INSTANCE.name();
    Optional<MidiDevice> optional = MidiDevices.fromName(MidiPutPredicate.INSTANCE, "Gervill");
    MidiDevice midiDevice = optional.orElseThrow();
    // try (MidiPut midiPut = ) {
    try (RemoteMidiPutServer remoteMidiPutServer = new RemoteMidiPutServer(DirectMidiPut.of(midiDevice))) {
      ShortMessage shortMessage = new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 80);
      remoteMidiPutServer.remote_sendMessageBytes(shortMessage.getMessage(), -1);
      Thread.sleep(1000);
      Path path = Unprotect.resourcePath("ch/alpine/bridge/midi/bwv1086.mid");
      byte[] bytes = Files.readAllBytes(path);
      remoteMidiPutServer.remote_startSequenceBytes(bytes);
      assertTrue(remoteMidiPutServer.remote_isRunning());
      Thread.sleep(3_000);
    }
  }
}
