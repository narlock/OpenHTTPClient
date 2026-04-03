package com.narlock.ui;

import java.awt.*;
import javax.swing.*;

/**
 * The panel that will appear on the right side of the frame. This panel serves the purpose of
 * simply displaying the curl command that is created using OpenCurlUI's input panel.
 *
 * @author narlock
 */
public class SnippetPanel extends JPanel {
  public SnippetPanel() {
    setBackground(Color.GRAY);
    add(new JLabel("Snippet"));
  }
}
