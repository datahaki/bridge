// code by jph
package ch.alpine.bridge.dict;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Base64DecoderTest {
  @Test
  void test() {
    String string = "aAZz09+/";
    long value = Base64Decoder.INSTANCE.toValue(string);
    long expec = 114376922357695L;
    assertEquals(value, expec);
    String backcn = Base64Decoder.INSTANCE.toString(value);
    assertEquals(string, backcn);
  }

  @Test
  void testInt() {
    String string = "Z09+/";
    long value = Base64Decoder.INSTANCE.toValue(string);
    long expec = 433315775;
    assertEquals(value, expec);
    String backcn = Base64Decoder.INSTANCE.toString(value);
    assertEquals(string, backcn);
  }

  @Test
  void test1() {
    String string = "Z";
    long value = Base64Decoder.INSTANCE.toValue(string);
    long expec = 25;
    assertEquals(value, expec);
    String backcn = Base64Decoder.INSTANCE.toString(value);
    assertEquals(string, backcn);
  }

  @Test
  void testA() {
    long value = Base64Decoder.INSTANCE.toValue("A");
    long expec = 0;
    assertEquals(value, expec);
    String backcn = Base64Decoder.INSTANCE.toString(value);
    assertEquals("", backcn);
  }
  
  @Test
  void testSuperMax() {
    String backcn = Base64Decoder.INSTANCE.toString(0xffffffffffffffffL);
    assertEquals(backcn, "P//////////");
  }

}
