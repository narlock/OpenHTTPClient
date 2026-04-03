package com.narlock.util;

import static com.narlock.util.Constants.APPLICATION_NAME;

import javax.swing.*;

/**
 * Displays fatal error windows when something unexpected happens. Codes are dependent on the class
 * that ultimately throws the error. For example, if the game panel throws the error, the code will
 * begin with `GP`. The number will be dependent on where exactly the location of the error
 * occurred.
 *
 * @author narlock
 */
public class FatalErrorPane {

  public static boolean fatalErrorThrown = false;
  public static final String CODE_STRING = "<br><br>Error Code: %s";
  public static final ImageIcon ICON = null;
  public static final String UNEXPECTED_ERROR_MESSAGE = "A fatal error occurred ";

  public static void unexpected(String code) {
    if (!fatalErrorThrown) {
      fatalErrorThrown = true;
      JOptionPane.showMessageDialog(
          null,
          String.format(UNEXPECTED_ERROR_MESSAGE + CODE_STRING, code),
          APPLICATION_NAME,
          JOptionPane.INFORMATION_MESSAGE,
          ICON);
      System.exit(1);
    }
  }
}
