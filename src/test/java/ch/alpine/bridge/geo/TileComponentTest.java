// code by jph, gemini
package ch.alpine.bridge.geo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseEvent;

import javax.swing.JFrame;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class TileComponentTest implements ManipulateProvider {
  @Override
  public Container getContainer() {
    TileComponent geoComponent = new TileComponent();
    geoComponent.setTilePixel(new TilePixel(new Tile(4, 8, 8), 256, 128, 230));
    return geoComponent;
  }

  @Test
  void test123() {
    JFrame jFrame = new TileComponentTest().runStandalone();
    jFrame.setVisible(false);
  }

  private static TileComponent createComponent(int width, int height, TilePixel initial) {
    TileComponent component = new TileComponent();
    component.setSize(new Dimension(width, height));
    component.setTilePixel(initial);
    return component;
  }

  @Disabled
  @Test
  void testShiftAndEnforceBoundsDirectly() {
    TileComponent component = createComponent(400, 300, new TilePixel(new Tile(2, 2, 2), 256, 0, 0));
    component.setTilePixel(component.getTilePixel().shiftCyclic(-2000, -2000));
    TilePixel clamped = component.getTilePixel();
    long gx = (long) clamped.tile().x() * clamped.wid() + clamped.pix();
    long gy = (long) clamped.tile().y() * clamped.wid() + clamped.piy();
    assertEquals(200L, gx);
    assertEquals(150L, gy);
  }

  @Disabled
  @Test
  void testMinZoomScalesWithViewportSize() {
    TilePixel start = new TilePixel(new Tile(0, 0, 0), 256, 128, 128);
    // 256 px at z=0 covers a 200x200 viewport -> z_min = 0
    TileComponent small = createComponent(200, 200, start);
    assertEquals(0, small.getTilePixel().tile().z());
    // 256 px at z=0 is smaller than 600 px; z=1 gives 512 px; z=2 gives 1024 px -> z_min = 2
    TileComponent medium = createComponent(600, 300, start);
    assertEquals(2, medium.getTilePixel().tile().z());
    // Tall viewport governs maxSide: 1200 px requires at least z=3 (2048 px)
    TileComponent tall = createComponent(400, 1200, start);
    assertEquals(3, tall.getTilePixel().tile().z());
  }

  @Disabled
  @Test
  void testZoomClampingOnResizeAndSetTilePixel() {
    TileComponent component = createComponent(300, 300, new TilePixel(new Tile(1, 1, 2), 256, 128, 128));
    assertEquals(2, component.getTilePixel().tile().z());
    // Expanding viewport raises required min zoom from 2 to 4 (4096 px >= 2500 px)
    component.setSize(new Dimension(2500, 1000));
    component.paintComponent(component.getGraphics() != null
        ? component.getGraphics()
        : new java.awt.image.BufferedImage(2500, 1000, java.awt.image.BufferedImage.TYPE_INT_ARGB).createGraphics());
    assertTrue(component.getTilePixel().tile().z() >= 4);
    // Explicitly setting a zoom smaller than minZoom is clamped upward
    component.setTilePixel(new TilePixel(new Tile(0, 0, 1), 256, 64, 64));
    assertTrue(component.getTilePixel().tile().z() >= 4);
  }

  @Test
  void testDragLimitsPreventUncoveredEdges() {
    int z = 2; // 4x4 tiles, 1024 px total width and height at wid=256
    TilePixel center = new TilePixel(new Tile(2, 2, z), 256, 0, 0); // global (512, 512)
    TileComponent component = createComponent(400, 300, center);
    component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_PRESSED, 1L, 0, 500, 500, 1, false));
    component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_DRAGGED, 2L, 0, 0, 0, 1, false));
    component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_RELEASED, 3L, 0, 0, 0, 1, false));
    TilePixel afterTopLeftDrag = component.getTilePixel();
    long gxTopLeft = (long) afterTopLeftDrag.tile().x() * afterTopLeftDrag.wid() + afterTopLeftDrag.pix();
    long gyTopLeft = (long) afterTopLeftDrag.tile().y() * afterTopLeftDrag.wid() + afterTopLeftDrag.piy();
    assertTrue(gxTopLeft >= 200L);
    assertTrue(gyTopLeft >= 150L);
    component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_PRESSED, 4L, 0, 0, 0, 1, false));
    component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_DRAGGED, 5L, 0, 800, 800, 1, false));
    component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_RELEASED, 6L, 0, 800, 800, 1, false));
    TilePixel afterBottomRightDrag = component.getTilePixel();
    long gxBotRight = (long) afterBottomRightDrag.tile().x() * afterBottomRightDrag.wid() + afterBottomRightDrag.pix();
    long gyBotRight = (long) afterBottomRightDrag.tile().y() * afterBottomRightDrag.wid() + afterBottomRightDrag.piy();
    assertTrue(gxBotRight <= 1024L - 200L);
    assertTrue(gyBotRight <= 1024L - 150L);
  }
}
