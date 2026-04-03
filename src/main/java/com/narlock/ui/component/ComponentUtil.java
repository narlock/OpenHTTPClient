package com.narlock.ui.component;

import com.narlock.OpenHTTPClientApplication;
import java.awt.*;
import java.util.Stack;

/**
 * Utility class for components
 *
 * @author narlock
 */
public class ComponentUtil {

  public static void configureContainer(Container container) {
    for (Component component : container.getComponents()) {
      configureComponent(component);
    }
  }

  public static void configureComponent(Component component) {
    component.setFont(
        component.getFont().deriveFont(OpenHTTPClientApplication.settings.getFontSize()));
  }

  public static void setContainerEnabled(Container container, boolean enabled) {
    container.setEnabled(enabled);

    Stack<Container> stack = new Stack<>();
    stack.push(container);

    while (!stack.isEmpty()) {
      Container current = stack.pop();

      for (Component comp : current.getComponents()) {
        comp.setEnabled(enabled);

        if (comp instanceof Container child) {
          stack.push(child);
        }
      }
    }
  }
}
