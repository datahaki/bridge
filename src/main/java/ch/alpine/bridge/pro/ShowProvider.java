//// code by jph
// package ch.alpine.bridge.pro;
//
// import java.awt.Window;
//
// import javax.imageio.ImageIO;
// import javax.swing.JFrame;
//
// import ch.alpine.bridge.awt.AwtUtil;
// import ch.alpine.bridge.awt.WindowBounds;
// import ch.alpine.bridge.fig.Show;
// import ch.alpine.bridge.io.ResourceLocator;
// import ch.alpine.bridge.lang.FriendlyFormat;
// import ch.alpine.bridge.swing.LookAndFeels;
//
// public non-sealed interface ShowProvider extends RunProvider {
// Show getShow();
//
// @Override
// default Window runStandalone() {
// ImageIO.setUseCache(false);
// LookAndFeels.autoDetect();
// ResourceLocator resourceLocator = ResourceLocator.of(getClass());
// JFrame jFrame = ShowWindow.asFrame(getShow());
// jFrame.setTitle(FriendlyFormat.defaultTitle(getClass()));
// WindowBounds.persistent(jFrame, resourceLocator.properties(WindowBounds.class));
// AwtUtil.ctrlW(jFrame);
// jFrame.setVisible(true);
// return jFrame;
// }
// }
