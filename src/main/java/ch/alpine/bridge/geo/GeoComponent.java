// code by jph
package ch.alpine.bridge.geo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.MouseInputListener;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.ShowOptions;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.fig.grd.TickToString;
import ch.alpine.bridge.fig.tic.TicksDec;
import ch.alpine.bridge.gfx.TextContour;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Round;

/** Careful: the field tilePixel has to be initialized */
public class GeoComponent extends JComponent {
  private static final Scalar REPEAT = Quantity.of(0.05, "s");
  private static final int ZOOM_RES = 5;
  private static final int BASE_TILE_SIZE = 256;
  // ---
  private final Map<TileServer, MapImagesCache> cache = new IdentityHashMap<>();
  /** center */
  private TilePixel tilePixel;
  public TileServer tileServer = TileServers.OpenStreetMap;
  public Boolean crosshair = true;
  public Boolean ticks = true;
  public Boolean gridlines = true;
  public Boolean pngSize = true;
  public Color gridLineColor = new Color(128, 128, 128, 64);
  public boolean axis_x = true;
  public boolean axis_y = true;
  private int timer_interp_c;
  private int z_dest;
  private final ActionListener actionListener = new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
      Point point = MouseInfo.getPointerInfo().getLocation();
      SwingUtilities.convertPointFromScreen(point, GeoComponent.this);
      Dimension dimension = getSize();
      Point center = AwtUtil.center(dimension);
      int dx = point.x - center.x;
      int dy = point.y - center.y;
      Scalar delta = RealScalar.of(z_dest).subtract(tilePixel.fractionalResolution());
      TilePixel s1 = tilePixel.shift(dx, dy);
      Scalar d_wid = delta.multiply(Rational.of(BASE_TILE_SIZE, timer_interp_c));
      int intValueExact = Round.intValueExact(d_wid);
      Optional<TilePixel> optional = s1.widIncr(intValueExact, tileServer.z_max());
      if (optional.isPresent()) {
        tilePixel = optional.orElseThrow().shift(-dx, -dy);
        enforceBounds();
        repaint();
      }
      if (--timer_interp_c <= 0)
        timer.stop();
    }
  };
  private final Timer timer = new Timer(SI.MILLISECONDS.intValue(REPEAT), actionListener);

  private int minZoom() {
    Dimension size = getSize();
    int maxSide = Math.max(1, Math.max(size.width, size.height));
    int z = 0;
    while (z < tileServer.z_max() && ((long) BASE_TILE_SIZE << z) < maxSide)
      ++z;
    return z;
  }

  private void enforceBounds() {
    int zMin = minZoom();
    if (z_dest < zMin)
      z_dest = zMin;
    int z = tilePixel.tile().z();
    if (z < zMin) {
      int deltaPx = (BASE_TILE_SIZE << zMin) - (BASE_TILE_SIZE << z);
      tilePixel = tilePixel.widIncr(deltaPx, tileServer.z_max()).orElse(tilePixel);
      z = tilePixel.tile().z();
    }
    Dimension size = getSize();
    long tilesPerAxis = 1L << z;
    long worldPx = Math.round((double) tilesPerAxis * tilePixel.wid());
    long centerX = tilePixel.absX();
    long centerY = tilePixel.absY();
    long minX = Math.min(worldPx / 2L, size.width / 2L);
    long maxX = Math.max(minX, worldPx - (size.width - size.width / 2L));
    long minY = Math.min(worldPx / 2L, size.height / 2L);
    long maxY = Math.max(minY, worldPx - (size.height - size.height / 2L));
    int dx = (int) (Math.clamp(centerX, minX, maxX) - centerX);
    int dy = (int) (Math.clamp(centerY, minY, maxY) - centerY);
    if (dx != 0 || dy != 0)
      tilePixel = tilePixel.shift(dx, dy);
  }

  public TilePixel fromPoint(Point point) {
    Dimension dimension = getSize();
    Point center = AwtUtil.center(dimension);
    int dx = point.x - center.x;
    int dy = point.y - center.y;
    return tilePixel.shift(dx, dy);
  }

  public TilePixel origin() {
    return fromPoint(new Point(0, 0));
  }

  public GeoComponent() {
    addMouseWheelListener(event -> {
      int zMin = minZoom();
      z_dest -= event.getWheelRotation();
      z_dest = Math.min(Math.max(zMin, z_dest), tileServer.z_max());
      timer_interp_c = ZOOM_RES;
      timer.restart();
    });
    MouseInputListener mouseInputListener = new MouseInputAdapter() {
      private Point down;

      @Override
      public void mousePressed(MouseEvent event) {
        down = event.getPoint();
      }

      @Override
      public void mouseDragged(MouseEvent event) {
        Point point = event.getPoint();
        if (Objects.nonNull(down)) { // down may be null in rare cases
          int dx = down.x - point.x;
          int dy = down.y - point.y;
          int f = tilePixel.tile().z() / 3 + 1;
          setTilePixel(tilePixel.shift(dx * f, dy * f));
          repaint();
        }
        down = point;
      }

      @Override
      public void mouseReleased(MouseEvent e) {
        down = null;
      }
    };
    addMouseListener(mouseInputListener);
    addMouseMotionListener(mouseInputListener);
  }

  public MapImagesCache getCache() {
    return cache.computeIfAbsent(tileServer, TileServer::cache);
  }

  private ShowableConfig createShowableConfig(Graphics _g, Rectangle rectangle) {
    TilePixel origin = fromPoint(new Point(0, 0));
    ShowOptions showOptions = new ShowOptions();
    AxisMercator axisMercator = new AxisMercator(origin);
    showOptions.axisOptionsY.axisMap = axisMercator;
    showOptions.axisOptionsY.flags.set(AxisOption.INCR, false);
    return showOptions.config(rectangle, origin.cbb_center(rectangle));
  }

  @Override
  protected final void paintComponent(Graphics _g) {
    enforceBounds();
    Graphics2D graphics = (Graphics2D) _g;
    Dimension dimension = getSize();
    TilePixel origin = fromPoint(new Point(0, 0));
    Rectangle rectangle = new Rectangle(new Point(0, 0), dimension);
    GeoGraphics.draw(graphics, tileServer, rectangle, origin);
    RenderQuality.setQuality(graphics);
    RenderQuality.smoothLine(graphics, false);
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
    TextContour textContour = TextContour.of(graphics);
    final Point center = AwtUtil.center(dimension);
    final ShowableConfig showableConfig = createShowableConfig(_g, rectangle);
    if (ticks && 2 < tilePixel.tile().z()) {
      ScalarUnaryOperator suo = SI.DEGREES.unitConvert();
      graphics.setStroke(new BasicStroke()); // thickness of outline
      FontMetrics fontMetrics = graphics.getFontMetrics();
      if (axis_x) { // lon along "X - axis"
        Scalar min = suo.apply(tilePixel.shift(-center.x, 0).lon_lat_center().Get(0));
        Scalar max = suo.apply(tilePixel.shift(+center.x, 0).lon_lat_center().Get(0));
        while (Scalars.lessThan(max, min))
          max = max.add(Quantity.of(360, "deg"));
        Clip clip = Clips.interval(min, max);
        if (Scalars.nonZero(clip.length())) {
          List<Scalar> list = TicksDec.DENSE.stream(clip, Rational.of(100, dimension.width)).toList();
          int height = fontMetrics.getDescent();
          for (Scalar tick : list) {
            int x = (int) Math.round(showableConfig.axisConfigX().model2pixel(tick));
            if (gridlines) {
              graphics.setColor(gridLineColor);
              graphics.drawLine(x, 0, x, dimension.height);
            }
            int y = dimension.height - 20;
            graphics.setColor(Color.BLACK);
            graphics.drawLine(x, y - 10, x, dimension.height);
            textContour.draw(" " + TickToString.formatValue(tick), x, dimension.height - height - 2);
          }
        }
      }
      if (axis_y) { // lat along "Y - axis"
        Scalar max = suo.apply(tilePixel.shift(0, -center.y).lon_lat_center().Get(1));
        Scalar min = suo.apply(tilePixel.shift(0, +center.y).lon_lat_center().Get(1));
        while (Scalars.lessThan(max, min))
          max = max.add(Quantity.of(180, "deg"));
        Clip clip = Clips.interval(min, max);
        List<Scalar> list = TicksDec.DENSE.stream(clip, Rational.of(100, dimension.height)).toList();
        // establish longest string, e.g. "47.15"
        OptionalInt optionalInt = list.stream().map(TickToString::formatValue).mapToInt(fontMetrics::stringWidth).max();
        if (optionalInt.isPresent()) {
          int width = optionalInt.getAsInt() + 5;
          for (Scalar tick : list)
            try {
              int x = dimension.width - width;
              int y = (int) Math.round(showableConfig.axisConfigY().model2pixel(tick));
              if (gridlines) {
                graphics.setColor(gridLineColor);
                graphics.drawLine(0, y, dimension.width, y);
              }
              graphics.setColor(Color.BLACK);
              graphics.drawLine(x, y, dimension.width, y);
              String string = TickToString.formatValue(tick);
              textContour.draw(string, dimension.width - width, y - 2);
            } catch (Exception e) {
              System.err.println("out of range");
            }
        }
      }
    }
    /* upper left corner */
    if (crosshair) { // draw crosshair
      graphics.setStroke(new BasicStroke());
      graphics.setColor(new Color(255, 0, 0, 192));
      int r = 3;
      graphics.drawLine(center.x - r, center.y, center.x + r, center.y);
      graphics.drawLine(center.x, center.y - r, center.x, center.y + r);
      textContour.draw("z=" + tilePixel.fractionalResolution(), 2, 20);
      textContour.draw("" + showableConfig.cbb().clip(0), 2, 20 + 16);
      textContour.draw("" + showableConfig.cbb().clip(1), 2, 20 + 16 + 16);
    }
    renderMore(graphics, showableConfig);
  }

  /** override if necessary
   * -
   * - @param graphics */
  public void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
    // ---
  }

  public TilePixel getTilePixel() {
    return tilePixel;
  }

  public void setTilePixel(TilePixel tilePixel) {
    z_dest = tilePixel.tile().z();
    this.tilePixel = tilePixel;
    enforceBounds();
  }
}
