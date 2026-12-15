// code by jph
package ch.alpine.bridge.midi.get;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.Receiver;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.qty.Quantity;

public enum ConsoleReceiver implements Receiver {
  INSTANCE;

  @Override
  public void send(MidiMessage midiMessage, long timeStamp) {
    Scalar scalar = SI.SECONDS.unitConvert(Quantity.of(timeStamp, "us"));
    byte[] message = midiMessage.getMessage();
    System.out.println(FriendlyFormat.of(message) + " " + scalar.maps(DecimalForm._6));
  }

  @Override
  public void close() {
    // ---
  }
}
