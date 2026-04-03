package com.narlock.ui.listener;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.Settings;
import com.narlock.ui.component.ComponentUtil;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

/**
 * Custom WindowListener for the main frame. Asks the user if they wish to exit the program before
 * terminating.
 *
 * @author narlock
 */
public class ExitWindowListener extends WindowAdapter {
  private final JFrame rootFrame;

  public ExitWindowListener(JFrame rootFrame) {
    this.rootFrame = rootFrame;
  }

  @Override
  public void windowClosing(WindowEvent e) {
    // Ensure if it was changed in settings it closes
    if (!OpenHTTPClientApplication.settings.isShowProgramCloseDialog()) {
      System.exit(0);
    }

    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    JLabel label = new JLabel("Are you sure you want to exit?");
    label.setAlignmentX(JComponent.CENTER_ALIGNMENT);
    JPanel confirmPanel = new JPanel();
    confirmPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
    JCheckBox checkBox = new JCheckBox();
    JLabel confirmLabel = new JLabel("Don't show again");

    panel.add(label);
    confirmPanel.add(checkBox);
    confirmPanel.add(confirmLabel);
    panel.add(confirmPanel);

    ComponentUtil.configureContainer(panel);
    ComponentUtil.configureContainer(confirmPanel);

    int confirm =
        JOptionPane.showOptionDialog(
            rootFrame,
            panel,
            "Exit?",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            null,
            null);
    if (confirm == JOptionPane.YES_OPTION) {
      if (checkBox.isSelected()) {
        OpenHTTPClientApplication.settings.setShowProgramCloseDialog(false);
        Settings.writeJson(OpenHTTPClientApplication.settings);
      }
      System.exit(0);
    }
  }
}
