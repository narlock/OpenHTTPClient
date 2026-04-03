package com.narlock.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * A basic logging class used for debugging.
 *
 * @author narlock
 */
public class Log {
  private static final boolean SPAMMY_DEBUG_LOGS = false;
  private static final boolean SHOW_DEBUG_LOGS = true;
  private static final boolean SHOW_INFO_LOGS = true;
  private static final boolean SHOW_WARN_LOGS = true;
  private static final boolean SHOW_ERROR_LOGS = true;

  /**
   * Prints a debug message if the debug flag is true
   *
   * @param location
   * @param message
   */
  public static void sdebug(String location, String message) {
    if (SPAMMY_DEBUG_LOGS) {
      String timeStamp =
          new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Calendar.getInstance().getTime());
      System.out.println(
          "\u001B[33m"
              + timeStamp
              + " [\u001B[32mDEBUG\u001B[33m] \u001B[35m"
              + location
              + " \u001B[37m: "
              + message
              + "\u001B[0m");
    }
  }

  /**
   * Prints a debug message if the debug flag is true
   *
   * @param location
   * @param message
   */
  public static void debug(String location, String message) {
    if (SHOW_DEBUG_LOGS) {
      String timeStamp =
          new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Calendar.getInstance().getTime());
      System.out.println(
          "\u001B[33m"
              + timeStamp
              + " [\u001B[32mDEBUG\u001B[33m] \u001B[35m"
              + location
              + " \u001B[37m: "
              + message
              + "\u001B[0m");
    }
  }

  /**
   * Prints an information message if the on flag is true
   *
   * @param location
   * @param message
   */
  public static void info(String location, String message) {
    if (SHOW_INFO_LOGS) {
      String timeStamp =
          new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Calendar.getInstance().getTime());
      System.out.println(
          "\u001B[33m"
              + timeStamp
              + " [\u001B[37mINFO\u001B[33m] \u001B[35m"
              + location
              + " \u001B[37m: "
              + message
              + "\u001B[0m");
    }
  }

  /**
   * Prints an error message if the on flag is true
   *
   * @param location
   * @param message
   */
  public static void error(String location, String message) {
    if (SHOW_ERROR_LOGS) {
      String timeStamp =
          new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Calendar.getInstance().getTime());
      System.out.println(
          "\u001B[33m"
              + timeStamp
              + " [\u001B[31mERROR\u001B[33m] \u001B[35m"
              + location
              + " \u001B[37m: "
              + message
              + "\u001B[0m");
    }
  }

  /**
   * Prints a warning message if the flag on is true
   *
   * @param location
   * @param message
   */
  public static void warn(String location, String message) {
    if (SHOW_WARN_LOGS) {
      String timeStamp =
          new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Calendar.getInstance().getTime());
      System.out.println(
          "\u001B[33m"
              + timeStamp
              + " [\u001B[31mWARN\u001B[33m] \u001B[35m"
              + location
              + " \u001B[37m: "
              + message
              + "\u001B[0m");
    }
  }
}
