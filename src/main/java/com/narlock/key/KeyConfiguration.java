package com.narlock.key;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.Settings;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;

public class KeyConfiguration {
  public static final KeyStroke UNDO_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_Z, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
  public static final KeyStroke REDO_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_Y, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());

  public static final KeyStroke CUT_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_X, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
  public static final KeyStroke COPY_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_C, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
  public static final KeyStroke PASTE_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_P, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());

  public static final KeyStroke PREFERENCES_KEY =
      KeyStroke.getKeyStroke(
          KeyEvent.VK_COMMA, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());

  public static final KeyStroke TOGGLE_EXPLORER_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_1, KeyEvent.ALT_DOWN_MASK);
  public static final KeyStroke TOGGLE_OUTPUT_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_2, KeyEvent.ALT_DOWN_MASK);
  public static final KeyStroke TOGGLE_SNIPPET_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_3, KeyEvent.ALT_DOWN_MASK);

  public static final KeyStroke ZOOM_IN_KEY =
      KeyStroke.getKeyStroke(
          KeyEvent.VK_EQUALS, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
  public static final KeyStroke ZOOM_OUT_KEY =
      KeyStroke.getKeyStroke(
          KeyEvent.VK_MINUS, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
  public static final KeyStroke RESET_ZOOM_KEY =
      KeyStroke.getKeyStroke(KeyEvent.VK_0, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());

  public static void configureKeyMap(JFrame frame) {
    JRootPane rootPane = frame.getRootPane();

    // TOGGLE EXPLORER: ALT + 1
    rootPane
        .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(TOGGLE_EXPLORER_KEY, "toggleExplorer");
    rootPane
        .getActionMap()
        .put(
            "toggleExplorer",
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent actionEvent) {
                OpenHTTPClientApplication.toggleExplorerPanel(
                    !OpenHTTPClientApplication.explorerPanel.isVisible());
              }
            });

    // TOGGLE OUTPUT: ALT + 2
    rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(TOGGLE_OUTPUT_KEY, "toggleOutput");
    rootPane
        .getActionMap()
        .put(
            "toggleOutput",
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent actionEvent) {
                OpenHTTPClientApplication.toggleOutputPanel(
                    !OpenHTTPClientApplication.outputPanel.isVisible());
              }
            });

    // Toggle Snippet Panel: ALT + 3
    rootPane
        .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(TOGGLE_SNIPPET_KEY, "toggleSnippet");
    rootPane
        .getActionMap()
        .put(
            "toggleSnippet",
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent actionEvent) {
                OpenHTTPClientApplication.toggleSnippetPanel(
                    !OpenHTTPClientApplication.snippetPanel.isVisible());
              }
            });

    // ZOOM IN: Ctrl + =
    rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ZOOM_IN_KEY, "zoomIn");
    rootPane
        .getActionMap()
        .put(
            "zoomIn",
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent e) {

                OpenHTTPClientApplication.settings.setFontSize(
                    OpenHTTPClientApplication.settings.getFontSize() + 1);
                OpenHTTPClientApplication.configureUIManager();
                Settings.writeJson(OpenHTTPClientApplication.settings);
              }
            });

    // ZOOM OUT: Ctrl + -
    rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ZOOM_OUT_KEY, "zoomOut");
    rootPane
        .getActionMap()
        .put(
            "zoomOut",
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent e) {
                OpenHTTPClientApplication.settings.setFontSize(
                    OpenHTTPClientApplication.settings.getFontSize() - 1);
                OpenHTTPClientApplication.configureUIManager();
                Settings.writeJson(OpenHTTPClientApplication.settings);
              }
            });

    // Reset Zoom: CTRL + O
    rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(RESET_ZOOM_KEY, "resetZoom");
    rootPane
        .getActionMap()
        .put(
            "resetZoom",
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent actionEvent) {
                OpenHTTPClientApplication.settings.setFontSize(Settings.DEFAULT_FONT_SIZE);
                OpenHTTPClientApplication.configureUIManager();
                Settings.writeJson(OpenHTTPClientApplication.settings);
              }
            });
  }
}
