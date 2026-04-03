package com.narlock.ui.listener;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.Settings;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Custom component adapter class for handling resizing the window and persisting the updated size
 * to disk.
 *
 * @author narlock
 */
public class WindowResizeComponentListener extends ComponentAdapter {
  @Override
  public void componentResized(ComponentEvent e) {
    OpenHTTPClientApplication.settings.setFrameWidth(OpenHTTPClientApplication.frame.getWidth());
    OpenHTTPClientApplication.settings.setFrameHeight(OpenHTTPClientApplication.frame.getHeight());
    Settings.writeJson(OpenHTTPClientApplication.settings);
  }
}
