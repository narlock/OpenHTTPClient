package com.narlock;

import static com.narlock.util.Constants.APPLICATION_NAME;
import static com.narlock.util.Constants.APPLICATION_VERSION;

import com.narlock.key.KeyConfiguration;
import com.narlock.model.Settings;
import com.narlock.model.request.RequestDirectory;
import com.narlock.model.request.RequestModel;
import com.narlock.ui.ExplorerPanel;
import com.narlock.ui.InputPanel;
import com.narlock.ui.OutputPanel;
import com.narlock.ui.SnippetPanel;
import com.narlock.ui.component.TopMenuBar;
import com.narlock.ui.listener.ExitWindowListener;
import com.narlock.ui.listener.WindowResizeComponentListener;
import java.awt.*;
import javax.swing.*;

/**
 * The main class for OpenHTTPClient
 *
 * @author narlock
 */
public class OpenHTTPClientApplication {
  public static Settings settings;
  public static RequestDirectory workspace;
  public static RequestModel selectedRequest; // request that is currently selected

  // the main frame
  public static JFrame frame;

  // frame panels
  public static ExplorerPanel explorerPanel;
  public static InputPanel inputPanel;
  public static OutputPanel outputPanel;
  public static SnippetPanel snippetPanel;

  // Divider locations for invisibile panels
  private static int explorerPanelDividerLocation = 200;
  private static int outputPanelDividerLocation = 400;
  private static int snippetPanelDividerLocation = 100;

  // split panes
  public static JSplitPane middleSplitPane;
  public static JSplitPane mainSplitLeftPane;
  public static JSplitPane mainSplitPane;

  public static void main(String[] args) {
    // loads settings from disk
    settings = Settings.readJson();
    workspace = RequestDirectory.loadWorkspace(settings.getCurrentWorkspacePath());

    SwingUtilities.invokeLater(
        () -> {
          frame = new JFrame(APPLICATION_NAME + " " + APPLICATION_VERSION);
          configureUIManager();

          // configure how the program will handle close operation
          frame.addWindowListener(new ExitWindowListener(frame));
          frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

          // configure resize window saving
          frame.addComponentListener(new WindowResizeComponentListener());

          // set size based on settings
          frame.setSize(settings.getFrameWidth(), settings.getFrameHeight());

          // set menu bar
          frame.setJMenuBar(new TopMenuBar());

          // initialize panels
          explorerPanel = new ExplorerPanel();
          inputPanel = new InputPanel();
          outputPanel = new OutputPanel();
          snippetPanel = new SnippetPanel();

          // configure split panes
          configureSplitPanes();

          // key configuration
          KeyConfiguration.configureKeyMap(frame);

          // display frame
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);

          // hide output and snippet panels
          toggleOutputPanel(false);
          toggleSnippetPanel(false);
        });
  }

  public static void configureUIManager() {
    Font font = new Font("SansSerif", Font.BOLD, (int) settings.getFontSize());
    UIManager.put("Button.font", font);
    UIManager.put("CheckBox.font", font);
    UIManager.put("RadioButton.font", font);
    UIManager.put("ToggleButton.font", font);
    UIManager.put("ComboBox.font", font);
    UIManager.put("Label.font", font);
    UIManager.put("List.font", font);
    UIManager.put("MenuBar.font", font);
    UIManager.put("Menu.font", font);
    UIManager.put("MenuItem.font", font);
    UIManager.put("PopupMenu.font", font);
    UIManager.put("Panel.font", font);
    UIManager.put("ScrollPane.font", font);
    UIManager.put("TabbedPane.font", font);
    UIManager.put("Table.font", font);
    UIManager.put("TableHeader.font", font);
    UIManager.put("TextField.font", font);
    UIManager.put("TextArea.font", font);
    UIManager.put("PasswordField.font", font);
    UIManager.put("TextPane.font", font);
    UIManager.put("EditorPane.font", font);
    UIManager.put("OptionPane.messageFont", font);
    UIManager.put("OptionPane.buttonFont", font);
    UIManager.put("Tree.font", font);
    UIManager.put("MenuItem.acceleratorFont", font);

    // Recursively set font for frame content (optional)
    setFontRecursively(frame.getContentPane(), font);

    // Update the menu bar explicitly
    if (frame.getJMenuBar() != null) {
      setFontRecursively(frame.getJMenuBar(), font);
    }

    // Refresh the UI
    SwingUtilities.updateComponentTreeUI(frame);
    frame.validate();
    frame.repaint();
    ;
  }

  public static void configureSplitPanes() {
    // configure middle split pane
    middleSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inputPanel, outputPanel);
    middleSplitPane.setResizeWeight(0.5);
    middleSplitPane.setOneTouchExpandable(true);

    // configure main split left pane
    mainSplitLeftPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, explorerPanel, middleSplitPane);
    mainSplitLeftPane.setResizeWeight(0.8);
    mainSplitLeftPane.setOneTouchExpandable(true);

    // configure main split pane
    mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, mainSplitLeftPane, snippetPanel);
    mainSplitPane.setResizeWeight(0.8);
    mainSplitPane.setOneTouchExpandable(true);

    // add main split to the frame
    frame.add(mainSplitPane);
  }

  /**
   * Toggles the explorer panel visibility
   *
   * @param show determines whether to show or hide panel
   */
  public static void toggleExplorerPanel(boolean show) {
    if (!show) {
      explorerPanelDividerLocation = mainSplitLeftPane.getDividerLocation();
      explorerPanel.setVisible(false);
      mainSplitLeftPane.setDividerSize(0);
      mainSplitLeftPane.setDividerLocation(0);
    } else {
      explorerPanel.setVisible(true);
      mainSplitLeftPane.setDividerSize(10);
      mainSplitLeftPane.setDividerLocation(explorerPanelDividerLocation);
    }

    frame.revalidate();
    frame.repaint();
  }

  /**
   * Toggles the output panel visibility
   *
   * @param show determines whether to show or hide panel
   */
  public static void toggleOutputPanel(boolean show) {
    if (!show) {
      outputPanelDividerLocation = middleSplitPane.getDividerLocation();
      outputPanel.setVisible(false);
      middleSplitPane.setDividerSize(0);
      middleSplitPane.setDividerLocation(0);
    } else {
      outputPanel.setVisible(true);
      middleSplitPane.setDividerSize(10);
      middleSplitPane.setDividerLocation(outputPanelDividerLocation);
    }

    frame.revalidate();
    frame.repaint();
  }

  /**
   * Toggles the snippet panel visibility
   *
   * @param show determines whether to show or hide panel
   */
  public static void toggleSnippetPanel(boolean show) {
    if (!show) {
      snippetPanelDividerLocation = mainSplitPane.getDividerLocation();
      snippetPanel.setVisible(false);
      mainSplitPane.setDividerSize(0);
      mainSplitPane.setDividerLocation(0);
    } else {
      snippetPanel.setVisible(true);
      mainSplitPane.setDividerSize(10);
      mainSplitPane.setDividerLocation(snippetPanelDividerLocation);
    }

    frame.revalidate();
    frame.repaint();
  }

  // Recursive font resize
  public static void setFontRecursively(Component comp, Font font) {
    comp.setFont(font);
    if (comp instanceof JMenu) {
      for (Component menuItem : ((JMenu) comp).getMenuComponents()) {
        setFontRecursively(menuItem, font);
      }
    } else if (comp instanceof Container) {
      for (Component child : ((Container) comp).getComponents()) {
        setFontRecursively(child, font);
      }
    }
  }

  public static void saveWorkspace() {
    RequestDirectory.saveWorkspace(workspace);
  }
}
