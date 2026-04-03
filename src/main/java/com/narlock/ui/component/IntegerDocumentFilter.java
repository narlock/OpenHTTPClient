package com.narlock.ui.component;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;

/**
 * Document filter that only allows for integers to be entered inside a text field.
 *
 * @author narlock
 */
public class IntegerDocumentFilter extends DocumentFilter {

  private static final int MAX_DIGITS = 18;

  @Override
  public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
      throws BadLocationException {

    Document doc = fb.getDocument();
    String current = doc.getText(0, doc.getLength());

    String newText = current.substring(0, offset) + string + current.substring(offset);

    if (isValid(newText)) {
      super.insertString(fb, offset, string, attr);
    }
  }

  @Override
  public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
      throws BadLocationException {

    Document doc = fb.getDocument();
    String current = doc.getText(0, doc.getLength());

    String newText = current.substring(0, offset) + text + current.substring(offset + length);

    if (isValid(newText)) {
      super.replace(fb, offset, length, text, attrs);
    }
  }

  private boolean isValid(String text) {
    if (text.isEmpty()) return true;

    return text.matches("\\d*") && text.length() <= MAX_DIGITS;
  }
}
