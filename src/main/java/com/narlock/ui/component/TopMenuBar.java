package com.narlock.ui.component;

import static com.narlock.key.KeyConfiguration.*;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.Settings;
import javax.swing.*;

/**
 * The top menu bar. This class provides the implementation of the operations within the top menu
 * bar.
 *
 * @author narlock
 */
public class TopMenuBar extends JMenuBar {

  // file menu
  private final JMenu fileMenu = new JMenu("File");
  private final JMenuItem newHttpRequestMenuItem = new JMenuItem("New HTTP Request");
  private final JMenuItem newRequestGroupMenuItem = new JMenuItem("New Request Group");
  private final JMenuItem newRequestGroupFromOpenAPISpecMenuItem =
      new JMenuItem("New Request Group from OpenAPI Spec");
  private final JMenuItem importRequestGroupMenuItem = new JMenuItem("Import Request Group");
  private final JMenuItem exportRequestGroupMenuItem = new JMenuItem("Export Request Group");
  private final JMenuItem selectWorkspaceMenuItem = new JMenuItem("Select Workspace");
  private final JMenuItem exportWorkspaceMenuItem = new JMenuItem("Export Workspace");

  // edit menu
  private final JMenu editMenu = new JMenu("Edit");
  private final JMenuItem undoMenuItem = new JMenuItem("Undo");
  private final JMenuItem redoMenuItem = new JMenuItem("Redo");
  private final JMenuItem preferencesMenuItem = new JMenuItem("Preferences");

  // view menu
  private final JMenu viewMenu = new JMenu("View");
  private final JMenuItem toggleExplorerPanelMenuItem = new JMenuItem("Toggle Explorer Panel");
  private final JMenuItem toggleOutputPanelMenuItem = new JMenuItem("Toggle Output Panel");
  private final JMenuItem toggleSnippetPanelMenuItem = new JMenuItem("Toggle Snippet Panel");
  private final JMenuItem zoomInMenuItem = new JMenuItem("Zoom In");
  private final JMenuItem zoomOutMenuItem = new JMenuItem("Zoom Out");
  private final JMenuItem resetZoomMenuItem = new JMenuItem("Reset Zoom");

  // constructs top menu bar
  public TopMenuBar() {
    // add file menu items to file menu
    fileMenu.add(newHttpRequestMenuItem);
    fileMenu.add(newRequestGroupMenuItem);
    fileMenu.add(newRequestGroupFromOpenAPISpecMenuItem);
    fileMenu.addSeparator();
    fileMenu.add(importRequestGroupMenuItem);
    fileMenu.add(exportRequestGroupMenuItem);
    fileMenu.addSeparator();
    fileMenu.add(selectWorkspaceMenuItem);
    fileMenu.add(exportWorkspaceMenuItem);

    // add edit menu items to edit menu
    editMenu.add(undoMenuItem);
    editMenu.add(redoMenuItem);
    editMenu.addSeparator();
    editMenu.add(preferencesMenuItem);

    // add view menu items to view menu
    viewMenu.add(toggleExplorerPanelMenuItem);
    viewMenu.add(toggleOutputPanelMenuItem);
    viewMenu.add(toggleSnippetPanelMenuItem);
    viewMenu.addSeparator();
    viewMenu.add(zoomInMenuItem);
    viewMenu.add(zoomOutMenuItem);
    viewMenu.add(resetZoomMenuItem);

    // add menus to menu bar
    add(fileMenu);
    //    add(editMenu);
    add(viewMenu);

    configureFileMenuActions();
    configureEditMenuActions();
    configureViewMenuActions();
  }

  private void configureFileMenuActions() {}

  private void configureEditMenuActions() {
    undoMenuItem.setAccelerator(UNDO_KEY);
    redoMenuItem.setAccelerator(REDO_KEY);
    preferencesMenuItem.setAccelerator(PREFERENCES_KEY);
  }

  private void configureViewMenuActions() {
    toggleExplorerPanelMenuItem.addActionListener(
        e -> {
          OpenHTTPClientApplication.toggleExplorerPanel(
              !OpenHTTPClientApplication.explorerPanel.isVisible());
        });
    toggleExplorerPanelMenuItem.setAccelerator(TOGGLE_EXPLORER_KEY);
    toggleOutputPanelMenuItem.addActionListener(
        e -> {
          OpenHTTPClientApplication.toggleOutputPanel(
              !OpenHTTPClientApplication.outputPanel.isVisible());
        });
    toggleOutputPanelMenuItem.setAccelerator(TOGGLE_OUTPUT_KEY);
    toggleSnippetPanelMenuItem.addActionListener(
        e -> {
          OpenHTTPClientApplication.toggleSnippetPanel(
              !OpenHTTPClientApplication.snippetPanel.isVisible());
        });
    toggleSnippetPanelMenuItem.setAccelerator(TOGGLE_SNIPPET_KEY);
    zoomInMenuItem.addActionListener(
        e -> {
          OpenHTTPClientApplication.settings.setFontSize(
              OpenHTTPClientApplication.settings.getFontSize() + 1);
          OpenHTTPClientApplication.configureUIManager();
          Settings.writeJson(OpenHTTPClientApplication.settings);
        });
    zoomInMenuItem.setAccelerator(ZOOM_IN_KEY);
    zoomOutMenuItem.addActionListener(
        e -> {
          OpenHTTPClientApplication.settings.setFontSize(
              OpenHTTPClientApplication.settings.getFontSize() - 1);
          OpenHTTPClientApplication.configureUIManager();
          Settings.writeJson(OpenHTTPClientApplication.settings);
        });
    zoomOutMenuItem.setAccelerator(ZOOM_OUT_KEY);
    resetZoomMenuItem.addActionListener(
        e -> {
          OpenHTTPClientApplication.settings.setFontSize(Settings.DEFAULT_FONT_SIZE);
          OpenHTTPClientApplication.configureUIManager();
          Settings.writeJson(OpenHTTPClientApplication.settings);
        });
    resetZoomMenuItem.setAccelerator(RESET_ZOOM_KEY);
  }
}
