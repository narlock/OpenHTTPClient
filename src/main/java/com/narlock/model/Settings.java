package com.narlock.model;

import static com.narlock.util.Constants.APPLICATION_NAME;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.narlock.util.FatalErrorPane;
import com.narlock.util.Log;
import java.io.File;
import java.io.IOException;

/**
 * The settings model for OpenHTTPClient
 *
 * @author narlock
 */
public class Settings {
  private int frameWidth, frameHeight;
  private boolean showProgramCloseDialog;
  private float fontSize;
  private String currentWorkspacePath;
  private boolean overrideAuthorizationWithHeader;

  @JsonIgnore public static final int DEFAULT_FONT_SIZE = 12;

  public static final String ROOT_PATH =
      System.getProperty("user.home") + File.separatorChar + "Documents";
  public static final String DEV_PATH = ROOT_PATH + File.separatorChar + "narlock";
  public static final String APPLICATION_PATH =
      DEV_PATH
          + File.separatorChar
          + APPLICATION_NAME; // also serves as the default workspace directory
  public static final String FILE_PATH = APPLICATION_PATH + File.separatorChar + "settings.json";
  public static final String DEFAULT_WORKSPACE_PATH =
      APPLICATION_PATH + File.separatorChar + "default-workspace.json";

  // default settings
  public Settings() {
    frameWidth = 800;
    frameHeight = 600;
    showProgramCloseDialog = true;
    fontSize = DEFAULT_FONT_SIZE;
    currentWorkspacePath = DEFAULT_WORKSPACE_PATH;
    overrideAuthorizationWithHeader = true;
  }

  public static Settings readJson() {
    File directory = new File(APPLICATION_PATH);
    if (!directory.exists()) {
      directory.mkdirs();
    }

    File file = new File(FILE_PATH);
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // Pretty printing

    try {
      if (file.exists()) {
        Settings settings = objectMapper.readValue(file, Settings.class);
        return settings;
      } else {
        // Create default settings object
        Settings defaultSettings = new Settings();

        // Write default settings to file
        objectMapper.writeValue(file, defaultSettings);

        return defaultSettings;
      }
    } catch (IOException e) {
      try {
        // handle unexpected error by reverting to default
        Log.warn(
            "Settings.readJson", "Unable to parse existing settings.json. Reverting to default");

        // Create default settings object
        Settings defaultSettings = new Settings();

        // Write default settings to file
        objectMapper.writeValue(file, defaultSettings);

        return defaultSettings;
      } catch (IOException e2) {
        e2.printStackTrace();
      }
    }

    FatalErrorPane.unexpected("SET1");
    throw new RuntimeException("Fatal error: unable to read/write new settings");
  }

  public static boolean writeJson(Settings settings) {
    File file = new File(FILE_PATH);
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // Pretty printing

    try {
      objectMapper.writeValue(file, settings);
      Log.debug("Settings.writeJson", "Settings saved successfully!");
      return true;
    } catch (IOException e) {
      // Handle exceptions (file not found, permission denied, etc.)
      e.printStackTrace();
    }

    FatalErrorPane.unexpected("SET2");
    return false;
  }

  public int getFrameWidth() {
    return frameWidth;
  }

  public void setFrameWidth(int frameWidth) {
    this.frameWidth = frameWidth;
  }

  public int getFrameHeight() {
    return frameHeight;
  }

  public void setFrameHeight(int frameHeight) {
    this.frameHeight = frameHeight;
  }

  public boolean isShowProgramCloseDialog() {
    return showProgramCloseDialog;
  }

  public void setShowProgramCloseDialog(boolean showProgramCloseDialog) {
    this.showProgramCloseDialog = showProgramCloseDialog;
  }

  public float getFontSize() {
    return fontSize;
  }

  public void setFontSize(float fontSize) {
    this.fontSize = fontSize;
  }

  public String getCurrentWorkspacePath() {
    return currentWorkspacePath;
  }

  public void setCurrentWorkspacePath(String currentWorkspacePath) {
    this.currentWorkspacePath = currentWorkspacePath;
  }

  public boolean isOverrideAuthorizationWithHeader() {
    return overrideAuthorizationWithHeader;
  }

  public void setOverrideAuthorizationWithHeader(boolean overrideAuthorizationWithHeader) {
    this.overrideAuthorizationWithHeader = overrideAuthorizationWithHeader;
  }
}
