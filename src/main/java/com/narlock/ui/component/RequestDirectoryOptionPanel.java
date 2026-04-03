package com.narlock.ui.component;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.request.RequestDirectory;
import com.narlock.model.request.authorization.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Request directory tabbed pane component for displaying the options for a request directory
 *
 * @author narlock
 */
public class RequestDirectoryOptionPanel extends JTabbedPane {
  private RequestDirectory requestDirectory;

  // authorization input panel
  private final JPanel authorizationInputPanel = new JPanel();
  private final JComboBox<AuthorizationScheme> authorizationMethodComboBox =
      new JComboBox<>(AuthorizationScheme.values());
  private final JPanel authorizationMethodInputPanel = new JPanel();

  // authorization type API key components
  private final JLabel authorizationAPIKeyKeyLabel = new JLabel("Key");
  private final JTextField authorizationAPIKeyKeyTextField = new JTextField(20);
  private final JLabel authorizationAPIKeyValueLabel = new JLabel("Value");
  private final JTextField authorizationAPIKeyValueTextField = new JTextField(20);
  private final JLabel authorizationAPIKeyAddToLabel = new JLabel("Add To");
  private final JComboBox<ApiKeyLocation> authorizationAPIKeyAddToComboBox =
      new JComboBox<>(ApiKeyLocation.values());

  // authorization type Bearer Token components
  private final JLabel authorizationBearerTokenTokenLabel = new JLabel("Token");
  private final JPasswordField authorizationBearerTokenTokenPasswordField = new JPasswordField(20);
  private final JCheckBox authorizationBearerTokenShowPasswordFieldCheckBox =
      new JCheckBox("Show Token");

  // authorization type Basic Auth components
  private final JLabel authorizationBasicAuthUsernameLabel = new JLabel("Username");
  private final JTextField authorizationBasicAuthUsernameTextField = new JTextField(20);
  private final JLabel authorizationBasicAuthPasswordLabel = new JLabel("Password");
  private final JPasswordField authorizationBasicAuthPasswordPasswordField = new JPasswordField(20);
  private final JCheckBox authorizationBasicAuthShowPasswordFieldCheckBox =
      new JCheckBox("Show Password");

  // variable input panel
  private final JPanel variablesInputPanel = new JPanel();
  private final JTable variablesTable =
      new JTable(new DefaultTableModel(new Object[] {"Name", "Value"}, 0));
  private final JScrollPane variablesScrollPane = new JScrollPane(variablesTable);
  private final JButton variablesAddButton = new JButton("+");
  private final JButton variablesRemoveButton = new JButton("-");

  public RequestDirectoryOptionPanel(RequestDirectory requestDirectory) {
    this.requestDirectory = requestDirectory;
    populateAuthorizationInformation();

    // populate variable input panel
    for (Map.Entry<String, String> variable : requestDirectory.getVariables().entrySet()) {
      DefaultTableModel model = (DefaultTableModel) variablesTable.getModel();
      model.addRow(new Object[] {variable.getKey(), variable.getValue()});
    }

    configureAuthorizationInputPanel();
    configureVariablesInputPanel();

    configureTabbedPane();
    setPreferredSize(new Dimension(300, 300));
  }

  private void populateAuthorizationInformation() {
    // populate authorization information
    AuthorizationScheme selectedRequestAuthorizationScheme =
        requestDirectory.getAuthorization().getScheme();
    switch (selectedRequestAuthorizationScheme) {
      case BEARER_TOKEN -> authorizationBearerTokenTokenPasswordField.setText(
          ((BearerTokenAuthorization) requestDirectory.getAuthorization()).getToken());
      case BASIC_AUTH -> {
        authorizationBasicAuthUsernameTextField.setText(
            ((BasicAuthorization) requestDirectory.getAuthorization()).getUsername());
        authorizationBasicAuthPasswordPasswordField.setText(
            ((BasicAuthorization) requestDirectory.getAuthorization()).getPassword());
      }
      case API_KEY -> {
        authorizationAPIKeyKeyLabel.setText(
            ((ApiKeyAuthorization) requestDirectory.getAuthorization()).getKey());
        authorizationAPIKeyValueLabel.setText(
            ((ApiKeyAuthorization) requestDirectory.getAuthorization()).getValue());
        authorizationAPIKeyAddToComboBox.setSelectedItem(
            ((ApiKeyAuthorization) requestDirectory.getAuthorization()).getLocation());
      }
    }
    authorizationMethodComboBox.setSelectedItem(selectedRequestAuthorizationScheme);
  }

  private void configureAuthorizationInputPanel() {
    authorizationInputPanel.setLayout(new BorderLayout());

    // configures components for API key authorization

    // configures components for Bearer Token authorization
    authorizationBearerTokenTokenPasswordField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent documentEvent) {
                // save workspace
                ((BearerTokenAuthorization) requestDirectory.getAuthorization())
                    .setToken(authorizationBearerTokenTokenPasswordField.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }

              @Override
              public void removeUpdate(DocumentEvent documentEvent) {
                // save workspace
                ((BearerTokenAuthorization) requestDirectory.getAuthorization())
                    .setToken(authorizationBearerTokenTokenPasswordField.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }

              @Override
              public void changedUpdate(DocumentEvent documentEvent) {
                // save workspace
                ((BearerTokenAuthorization) requestDirectory.getAuthorization())
                    .setToken(authorizationBearerTokenTokenPasswordField.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }
            });

    authorizationBearerTokenShowPasswordFieldCheckBox.addActionListener(
        e -> {
          if (authorizationBearerTokenShowPasswordFieldCheckBox.isSelected()) {
            authorizationBearerTokenTokenPasswordField.setEchoChar((char) 0); // shows text
          } else {
            authorizationBearerTokenTokenPasswordField.setEchoChar('•'); // hides text
          }
        });

    // configure layout style for authorization method input panel
    authorizationMethodInputPanel.setLayout(new GridBagLayout());

    // configures authorization panel layout
    authorizationInputPanel.add(authorizationMethodComboBox, BorderLayout.NORTH);
    authorizationInputPanel.add(authorizationMethodInputPanel, BorderLayout.CENTER);
    configureAuthorizationMethodInputPanel();

    // configure action handling
    authorizationMethodComboBox.addActionListener(e -> configureAuthorizationMethodInputPanel());
  }

  private void configureAuthorizationMethodInputPanel() {
    authorizationMethodInputPanel.removeAll();
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 10, 5, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1; // expands horizontally
    gbc.weighty = 0; // does not take vertical space
    gbc.anchor = GridBagConstraints.NORTH;

    // bearer token
    if (Objects.equals(
        authorizationMethodComboBox.getSelectedItem(), AuthorizationScheme.BEARER_TOKEN)) {
      gbc.gridx = 0;
      gbc.gridy = 0;
      ComponentUtil.configureComponent(authorizationBearerTokenTokenLabel);
      authorizationMethodInputPanel.add(authorizationBearerTokenTokenLabel, gbc);

      gbc.gridy = 1;
      ComponentUtil.configureComponent(authorizationBearerTokenTokenPasswordField);
      authorizationMethodInputPanel.add(authorizationBearerTokenTokenPasswordField, gbc);

      gbc.gridy = 4;
      ComponentUtil.configureComponent(authorizationBearerTokenShowPasswordFieldCheckBox);
      authorizationMethodInputPanel.add(authorizationBearerTokenShowPasswordFieldCheckBox, gbc);

      // set the current request's authorization method
      setSelectedRequestAuthorization(
          new BearerTokenAuthorization(authorizationBearerTokenTokenPasswordField.getText()));
    }

    // basic auth
    else if (Objects.equals(
        authorizationMethodComboBox.getSelectedItem(), AuthorizationScheme.BASIC_AUTH)) {
      gbc.gridx = 0;
      gbc.gridy = 0;
      ComponentUtil.configureComponent(authorizationBasicAuthUsernameLabel);
      authorizationMethodInputPanel.add(authorizationBasicAuthUsernameLabel, gbc);

      gbc.gridy = 1;
      ComponentUtil.configureComponent(authorizationBasicAuthUsernameTextField);
      authorizationMethodInputPanel.add(authorizationBasicAuthUsernameTextField, gbc);

      gbc.gridy = 2;
      ComponentUtil.configureComponent(authorizationBasicAuthPasswordLabel);
      authorizationMethodInputPanel.add(authorizationBasicAuthPasswordLabel, gbc);

      gbc.gridy = 3;
      ComponentUtil.configureComponent(authorizationBasicAuthPasswordPasswordField);
      authorizationMethodInputPanel.add(authorizationBasicAuthPasswordPasswordField, gbc);

      gbc.gridy = 4;
      ComponentUtil.configureComponent(authorizationBasicAuthShowPasswordFieldCheckBox);
      authorizationMethodInputPanel.add(authorizationBasicAuthShowPasswordFieldCheckBox, gbc);

      // set the current request's authorization method
      setSelectedRequestAuthorization(
          new BasicAuthorization(
              authorizationBasicAuthUsernameTextField.getText(),
              authorizationBasicAuthPasswordPasswordField.getText()));
    }

    // api key
    else if (Objects.equals(
        authorizationMethodComboBox.getSelectedItem(), AuthorizationScheme.API_KEY)) {
      gbc.gridx = 0;
      gbc.gridy = 0;
      ComponentUtil.configureComponent(authorizationAPIKeyKeyLabel);
      authorizationMethodInputPanel.add(authorizationAPIKeyKeyLabel, gbc);

      gbc.gridy = 1;
      ComponentUtil.configureComponent(authorizationAPIKeyKeyTextField);
      authorizationMethodInputPanel.add(authorizationAPIKeyKeyTextField, gbc);

      gbc.gridy = 2;
      ComponentUtil.configureComponent(authorizationAPIKeyValueLabel);
      authorizationMethodInputPanel.add(authorizationAPIKeyValueLabel, gbc);

      gbc.gridy = 3;
      ComponentUtil.configureComponent(authorizationAPIKeyValueTextField);
      authorizationMethodInputPanel.add(authorizationAPIKeyValueTextField, gbc);

      gbc.gridy = 4;
      ComponentUtil.configureComponent(authorizationAPIKeyAddToLabel);
      authorizationMethodInputPanel.add(authorizationAPIKeyAddToLabel, gbc);

      gbc.gridy = 5;
      ComponentUtil.configureComponent(authorizationAPIKeyAddToComboBox);
      authorizationMethodInputPanel.add(authorizationAPIKeyAddToComboBox, gbc);

      // set the current request's authorization method
      setSelectedRequestAuthorization(
          new ApiKeyAuthorization(
              authorizationAPIKeyKeyTextField.getText(),
              authorizationAPIKeyValueTextField.getText(),
              (ApiKeyLocation) authorizationAPIKeyAddToComboBox.getSelectedItem()));
    } else if (Objects.equals(
        authorizationMethodComboBox.getSelectedItem(), AuthorizationScheme.INHERIT_FROM_GROUP)) {
      setSelectedRequestAuthorization(new InheritGroupAuthorization());
    } else if (Objects.equals(
        authorizationMethodComboBox.getSelectedItem(), AuthorizationScheme.NO_AUTH)) {
      setSelectedRequestAuthorization(new NoAuthAuthorization());
    }

    authorizationInputPanel.revalidate();
    authorizationInputPanel.repaint();

    // save update to disk
    OpenHTTPClientApplication.saveWorkspace();
  }

  private void setSelectedRequestAuthorization(Authorization authorization) {
    if (requestDirectory != null) {
      requestDirectory.setAuthorization(authorization);
    }
  }

  private void configureVariablesInputPanel() {
    variablesInputPanel.setLayout(new BorderLayout());
    variablesScrollPane.setBorder(BorderFactory.createTitledBorder("Variables"));
    variablesInputPanel.add(variablesScrollPane, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel();
    buttonPanel.add(variablesAddButton);
    buttonPanel.add(variablesRemoveButton);
    variablesInputPanel.add(buttonPanel, BorderLayout.SOUTH);

    DefaultTableModel model = (DefaultTableModel) variablesTable.getModel();
    variablesAddButton.addActionListener(e -> model.addRow(new Object[] {"", ""}));
    variablesRemoveButton.addActionListener(
        e -> {
          int selectedRow = variablesTable.getSelectedRow();
          if (selectedRow != -1) {
            model.removeRow(selectedRow);
          }
        });
    model.addTableModelListener(
        e -> {
          Map<String, String> variables = new HashMap<>();

          for (int row = 0; row < model.getRowCount(); row++) {
            String name = (String) model.getValueAt(row, 0);
            String value = (String) model.getValueAt(row, 1);

            if (!name.isBlank() && !value.isBlank()) {
              variables.put(name, value);
            }
          }

          requestDirectory.setVariables(variables);
          OpenHTTPClientApplication.saveWorkspace();
        });
  }

  private void configureTabbedPane() {
    addTab("Authorization", authorizationInputPanel);
    addTab("Variables", variablesInputPanel);
  }
}
