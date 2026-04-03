package com.narlock.ui;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.request.HttpMethod;
import com.narlock.model.request.RequestBodyType;
import com.narlock.model.request.RequestModel;
import com.narlock.model.request.authorization.*;
import com.narlock.service.RequestService;
import com.narlock.ui.component.ComponentUtil;
import com.narlock.ui.component.IntegerDocumentFilter;
import com.narlock.util.RequestUtils;
import java.awt.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rtextarea.RTextScrollPane;

/**
 * The panel that will appear in the main portion of the frame. This panel serves the purpose of
 * providing an interface for constructing an HTTP request.
 *
 * @author narlock
 */
public class InputPanel extends JPanel {
  private final JPanel topPanel = new JPanel(new GridBagLayout());
  private final JComboBox<HttpMethod> methodComboBox = new JComboBox<>(HttpMethod.values());
  private final JTextField urlTextField = new JTextField();
  private final JButton runButton = new JButton("Run");

  // input option pane
  private final JTabbedPane requestOptionsTabbedPane = new JTabbedPane();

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

  // headers input panel
  private final JPanel headersInputPanel = new JPanel();
  private final JTable headersTable =
      new JTable(new DefaultTableModel(new Object[] {"Name", "Value"}, 0));
  private final JScrollPane headersScrollPane = new JScrollPane(headersTable);
  private final JButton headersAddButton = new JButton("+");
  private final JButton headersRemoveButton = new JButton("-");

  // request body input panel
  private final JPanel requestBodyInputPanel = new JPanel();
  private final JComboBox<RequestBodyType> requestBodyTypeComboBox =
      new JComboBox<>(RequestBodyType.values());
  private final JTable requestBodyMultipartFormTable =
      new JTable(new DefaultTableModel(new Object[] {"Key", "Value", "Content-Type"}, 0));
  private final JScrollPane requestBodyMultipartFormScrollPane =
      new JScrollPane(requestBodyMultipartFormTable);
  private final JButton requestBodyMultipartFormAddButton = new JButton("+");
  private final JButton requestBodyMultipartFormRemoveButton = new JButton("-");
  private final JTable requestBodyFormURLEncodedTable =
      new JTable(new DefaultTableModel(new Object[] {"Key", "Value"}, 0));
  private final JScrollPane requestBodyFormURLEncodedScrollPane =
      new JScrollPane(requestBodyFormURLEncodedTable);
  private final JButton requestBodyFormURLEncodedAddButton = new JButton("+");
  private final JButton requestBodyFormURLEncodedRemoveButton = new JButton("-");
  private final RSyntaxTextArea requestBodyTextArea = new RSyntaxTextArea(20, 60);
  private final RTextScrollPane requestBodyTextAreaScrollPane =
      new RTextScrollPane(requestBodyTextArea);

  // parameters input panel
  private final JPanel parametersInputPanel = new JPanel();
  private final JTable parametersQueryTable =
      new JTable(new DefaultTableModel(new Object[] {"Name", "Value"}, 0));
  private final JScrollPane parametersQueryScrollPane = new JScrollPane(parametersQueryTable);
  private final JButton parametersQueryAddButton = new JButton("+");
  private final JButton parametersQueryRemoveButton = new JButton("-");
  private final JTable parametersPathTable =
      new JTable(new DefaultTableModel(new Object[] {"Name", "Value"}, 0));
  private final JScrollPane parametersPathScrollPane = new JScrollPane(parametersPathTable);
  private final JButton parametersPathAddButton = new JButton("+");
  private final JButton parametersPathRemoveButton = new JButton("-");

  // settings input panel
  private final JPanel settingsInputPanel = new JPanel();
  private final JLabel settingsTimeoutLabel = new JLabel("Timeout (ms)");
  private final JTextField settingsTimeoutTextField = new JTextField(5);
  private final JLabel settingsFollowRedirectsLabel = new JLabel("Follow Redirects");
  private final JComboBox<Boolean> settingsFollowRedirectsComboBox =
      new JComboBox<>(new Boolean[] {true, false});

  public InputPanel() {
    setLayout(new BorderLayout());
    configureMethodAndUrlPanel();
    configureRequestOptionsPane();
    enableDisableInputPanelIfRequestNull();

    runButton.addActionListener(
        e -> {
          RequestService.executeRequest();
          ExplorerPanel.explorerHistoryListModel.add(
              0, new RequestModel(OpenHTTPClientApplication.selectedRequest));
        });
  }

  public void configureMethodAndUrlPanel() {
    configureMethodAndUrlPanelActions();

    topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.gridx = 0;
    gbc.weightx = 0;
    topPanel.add(methodComboBox, gbc);

    gbc.gridx = 1;
    gbc.weightx = 1.0;
    topPanel.add(urlTextField, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;
    topPanel.add(runButton, gbc);

    // add to panel
    add(topPanel, BorderLayout.NORTH);
  }

  public void configureMethodAndUrlPanelActions() {
    // sets foreground color of the combo box items based on http method selected
    methodComboBox.setRenderer(
        new DefaultListCellRenderer() {
          @Override
          public Component getListCellRendererComponent(
              JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label =
                (JLabel)
                    super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

            if (value instanceof HttpMethod method) {
              Color methodColor = method.getColor();
              if (methodColor != null) {
                label.setForeground(methodColor);
              }
            }

            return label;
          }
        });

    // sets the foreground color of the combo box based on http method selected
    methodComboBox.setForeground(
        ((HttpMethod) Objects.requireNonNull(methodComboBox.getSelectedItem()))
            .getColor()); // initializes color
    methodComboBox.addActionListener(
        e -> {
          methodComboBox.setForeground(
              ((HttpMethod) Objects.requireNonNull(methodComboBox.getSelectedItem())).getColor());
          OpenHTTPClientApplication.selectedRequest.setMethod(
              (HttpMethod) methodComboBox.getSelectedItem());
          ExplorerPanel.handleChange();
        });
  }

  public void configureRequestOptionsPane() {
    configureAuthorizationInputPanel();
    configureVariablesInputPanel();
    configureHeadersInputPanel();
    configureRequestBodyInputPanel();
    configureParametersInputPanel();
    configureSettingsInputPanel();

    // add input options to tabbed pane
    requestOptionsTabbedPane.addTab("Authorization", authorizationInputPanel);
    requestOptionsTabbedPane.addTab("Variables", variablesInputPanel);
    requestOptionsTabbedPane.addTab("Headers", headersInputPanel);
    requestOptionsTabbedPane.addTab("Body", requestBodyInputPanel);
    requestOptionsTabbedPane.addTab("Parameters", parametersInputPanel);
    requestOptionsTabbedPane.addTab("Settings", settingsInputPanel);

    add(requestOptionsTabbedPane, BorderLayout.CENTER);
  }

  public void configureAuthorizationInputPanel() {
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
                ((BearerTokenAuthorization)
                        OpenHTTPClientApplication.selectedRequest.getAuthorization())
                    .setToken(authorizationBearerTokenTokenPasswordField.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }

              @Override
              public void removeUpdate(DocumentEvent documentEvent) {
                // save workspace
                ((BearerTokenAuthorization)
                        OpenHTTPClientApplication.selectedRequest.getAuthorization())
                    .setToken(authorizationBearerTokenTokenPasswordField.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }

              @Override
              public void changedUpdate(DocumentEvent documentEvent) {
                // save workspace
                ((BearerTokenAuthorization)
                        OpenHTTPClientApplication.selectedRequest.getAuthorization())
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
    configureActionHandling();
  }

  public boolean modifiedByUrl = false;

  /**
   * Whenever the url text field is updated, we need to ensure that both the url and the query
   * parameters are properly preserved in the user interface and storage json. This method will
   * properly set the url for the selected request, ensure that the query parameters are configured
   * properly, and update UI components.
   */
  public void setUrlInfo() {
    modifiedByUrl = true;

    // set url
    OpenHTTPClientApplication.selectedRequest.setUrl(urlTextField.getText().split("\\?", 2)[0]);

    // sets query parameters
    OpenHTTPClientApplication.selectedRequest.setQueryParameters(
        parseQueryParams(urlTextField.getText()));

    // ensure UI is correct
    DefaultTableModel queryParametersTableModel =
        (DefaultTableModel) parametersQueryTable.getModel();
    queryParametersTableModel.setRowCount(0);
    for (Map.Entry<String, String> queryParameter :
        OpenHTTPClientApplication.selectedRequest.getQueryParameters().entrySet()) {
      queryParametersTableModel.addRow(
          new String[] {queryParameter.getKey(), queryParameter.getValue()});
    }

    // persist to disk
    OpenHTTPClientApplication.saveWorkspace();

    modifiedByUrl = false;
  }

  public void configureActionHandling() {
    urlTextField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent documentEvent) {
                setUrlInfo();
              }

              @Override
              public void removeUpdate(DocumentEvent documentEvent) {
                setUrlInfo();
              }

              @Override
              public void changedUpdate(DocumentEvent documentEvent) {
                setUrlInfo();
              }
            });

    authorizationMethodComboBox.addActionListener(e -> configureAuthorizationMethodInputPanel());

    requestBodyTypeComboBox.addActionListener(e -> configureRequestBodyInputPanel());

    requestBodyTextArea
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent documentEvent) {
                OpenHTTPClientApplication.selectedRequest.setBody(requestBodyTextArea.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }

              @Override
              public void removeUpdate(DocumentEvent documentEvent) {
                OpenHTTPClientApplication.selectedRequest.setBody(requestBodyTextArea.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }

              @Override
              public void changedUpdate(DocumentEvent documentEvent) {
                OpenHTTPClientApplication.selectedRequest.setBody(requestBodyTextArea.getText());
                OpenHTTPClientApplication.saveWorkspace();
              }
            });

    // configure multi part form request body actions
    DefaultTableModel requestBodyMultipartFormTableModel =
        (DefaultTableModel) requestBodyMultipartFormTable.getModel();
    requestBodyMultipartFormAddButton.addActionListener(
        e -> requestBodyMultipartFormTableModel.addRow(new Object[] {"", "", ""}));
    requestBodyMultipartFormRemoveButton.addActionListener(
        e -> {
          int selectedRow = requestBodyMultipartFormTable.getSelectedRow();
          if (selectedRow != -1) {
            requestBodyMultipartFormTableModel.removeRow(selectedRow);
          }
        });
    requestBodyMultipartFormTableModel.addTableModelListener(
        tableModelEvent -> {
          // parse multipart form table to csv string with new lines
          DefaultTableModel model = (DefaultTableModel) requestBodyMultipartFormTable.getModel();
          StringBuilder csvString = new StringBuilder();
          for (int row = 0; row < model.getRowCount(); row++) {
            String name = (String) model.getValueAt(row, 0);
            String value = (String) model.getValueAt(row, 1);
            String contentType = (String) model.getValueAt(row, 2);

            // skip if not empty
            if (name.isBlank() || value.isBlank() || contentType.isBlank()) {
              continue;
            }

            csvString
                .append(name)
                .append(',')
                .append(value)
                .append(',')
                .append(contentType)
                .append('\n');
          }
          OpenHTTPClientApplication.selectedRequest.setBody(csvString.toString());
          OpenHTTPClientApplication.saveWorkspace();
        });

    DefaultTableModel requestBodyFormURLEncodedTableModel =
        (DefaultTableModel) requestBodyFormURLEncodedTable.getModel();
    requestBodyFormURLEncodedAddButton.addActionListener(
        e -> requestBodyFormURLEncodedTableModel.addRow(new Object[] {"", ""}));
    requestBodyFormURLEncodedRemoveButton.addActionListener(
        e -> {
          int selectedRow = requestBodyFormURLEncodedTable.getSelectedRow();
          if (selectedRow != -1) {
            requestBodyFormURLEncodedTableModel.removeRow(selectedRow);
          }
        });
    requestBodyFormURLEncodedTableModel.addTableModelListener(
        tableModelEvent -> {
          // parse form url encoded table to csv string with new lines
          DefaultTableModel model = (DefaultTableModel) requestBodyFormURLEncodedTable.getModel();
          StringBuilder csvString = new StringBuilder();
          for (int row = 0; row < model.getRowCount(); row++) {
            String name = (String) model.getValueAt(row, 0);
            String value = (String) model.getValueAt(row, 1);

            // skip if empty
            if (name.isBlank() || value.isBlank()) {
              continue;
            }

            csvString.append(name).append(',').append(value).append(',').append('\n');

            OpenHTTPClientApplication.selectedRequest.setBody(csvString.toString());
            OpenHTTPClientApplication.saveWorkspace();
          }
        });

    // query parameters
    DefaultTableModel parametersQueryTableModel =
        (DefaultTableModel) parametersQueryTable.getModel();
    parametersQueryAddButton.addActionListener(
        e -> {
          JTextField keyField = new JTextField();
          JTextField valueField = new JTextField();

          Object[] message = {
            "Name:", keyField,
            "Value:", valueField
          };

          int option =
              JOptionPane.showConfirmDialog(
                  null, message, "Add Query Parameter", JOptionPane.OK_CANCEL_OPTION);

          if (option == JOptionPane.OK_OPTION) {
            String key = keyField.getText().trim();
            String value = valueField.getText().trim();

            // validation
            if (key.isEmpty() || value.isEmpty()) {
              JOptionPane.showMessageDialog(
                  null,
                  "Key and value cannot be empty.",
                  "Invalid Query Parameter",
                  JOptionPane.ERROR_MESSAGE);
              return;
            }

            if (key.contains("&")
                || key.contains("?")
                || value.contains("&")
                || value.contains("?")) {
              JOptionPane.showMessageDialog(
                  null,
                  "Key and value cannot contain '&' or '?'.",
                  "Invalid Query Parameter",
                  JOptionPane.ERROR_MESSAGE);
              return;
            }

            OpenHTTPClientApplication.selectedRequest
                .getQueryParameters()
                .put(key.trim(), value.trim());

            urlTextField.setText(
                OpenHTTPClientApplication.selectedRequest.getUrl()
                    + RequestUtils.buildQueryString(
                        OpenHTTPClientApplication.selectedRequest.getQueryParameters()));
          }
        });
    parametersQueryRemoveButton.addActionListener(
        e -> {
          int selectedRow = parametersQueryTable.getSelectedRow();
          if (selectedRow != -1) {
            parametersQueryTableModel.removeRow(selectedRow);
          }
        });
    parametersQueryTableModel.addTableModelListener(
        e -> {
          if (modifiedByUrl) {
            return;
          }

          LinkedHashMap<String, String> queryParameters = new LinkedHashMap<>();

          for (int row = 0; row < parametersQueryTableModel.getRowCount(); row++) {
            String name = (String) parametersQueryTableModel.getValueAt(row, 0);
            String value = (String) parametersQueryTableModel.getValueAt(row, 1);

            if (!name.isBlank() || !value.isBlank()) {
              queryParameters.put(name, value);
            }
          }

          OpenHTTPClientApplication.selectedRequest.setQueryParameters(queryParameters);
          urlTextField.setText(
              OpenHTTPClientApplication.selectedRequest.getUrl()
                  + RequestUtils.buildQueryString(
                      OpenHTTPClientApplication.selectedRequest.getQueryParameters()));
          OpenHTTPClientApplication.saveWorkspace();
        });

    DefaultTableModel parametersPathTableModel = (DefaultTableModel) parametersPathTable.getModel();
    parametersPathAddButton.addActionListener(
        e -> parametersPathTableModel.addRow(new Object[] {"", ""}));
    parametersPathRemoveButton.addActionListener(
        e -> {
          int selectedRow = parametersPathTable.getSelectedRow();
          if (selectedRow > -1) {
            parametersPathTableModel.removeRow(selectedRow);
          }
        });
    parametersPathTableModel.addTableModelListener(
        e -> {
          Map<String, String> pathParameters = new HashMap<>();

          for (int row = 0; row < parametersPathTableModel.getRowCount(); row++) {
            String name = (String) parametersPathTableModel.getValueAt(row, 0);
            String value = (String) parametersPathTableModel.getValueAt(row, 1);

            if (!name.isBlank() || !value.isBlank()) {
              pathParameters.put(name, value);
            }
          }

          OpenHTTPClientApplication.selectedRequest.setPathParameters(pathParameters);
          OpenHTTPClientApplication.saveWorkspace();
        });

    // settings
    settingsTimeoutTextField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent documentEvent) {
                handleTimeoutChange();
              }

              @Override
              public void removeUpdate(DocumentEvent documentEvent) {
                handleTimeoutChange();
              }

              @Override
              public void changedUpdate(DocumentEvent documentEvent) {
                handleTimeoutChange();
              }
            });

    settingsFollowRedirectsComboBox.addActionListener(
        e -> {
          OpenHTTPClientApplication.selectedRequest
              .getRequestSettings()
              .setAutomaticallyFollowRedirects(
                  (Boolean) settingsFollowRedirectsComboBox.getSelectedItem());
          OpenHTTPClientApplication.saveWorkspace();
        });
  }

  public void handleTimeoutChange() {
    if (settingsTimeoutTextField.getText().isBlank()) {
      OpenHTTPClientApplication.selectedRequest.getRequestSettings().setTimeout(0);
    } else {
      OpenHTTPClientApplication.selectedRequest
          .getRequestSettings()
          .setTimeout(Integer.parseInt(settingsTimeoutTextField.getText()));
      OpenHTTPClientApplication.saveWorkspace();
    }
  }

  public void configureAuthorizationMethodInputPanel() {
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
    if (OpenHTTPClientApplication.selectedRequest != null) {
      // set the current request's authorization method
      OpenHTTPClientApplication.selectedRequest.setAuthorization(authorization);
    }
  }

  public void configureVariablesInputPanel() {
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

          OpenHTTPClientApplication.selectedRequest.setVariables(variables);
          OpenHTTPClientApplication.saveWorkspace();
        });
  }

  public void configureHeadersInputPanel() {
    headersInputPanel.setLayout(new BorderLayout());
    headersScrollPane.setBorder(BorderFactory.createTitledBorder("Headers"));
    headersInputPanel.add(headersScrollPane, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel();
    buttonPanel.add(headersAddButton);
    buttonPanel.add(headersRemoveButton);
    headersInputPanel.add(buttonPanel, BorderLayout.SOUTH);

    DefaultTableModel model = (DefaultTableModel) headersTable.getModel();
    headersAddButton.addActionListener(e -> model.addRow(new Object[] {"", ""}));
    headersRemoveButton.addActionListener(
        e -> {
          int selectedRow = headersTable.getSelectedRow();
          if (selectedRow != -1) {
            model.removeRow(selectedRow);
          }
        });
    model.addTableModelListener(
        e -> {
          Map<String, String> headers = new HashMap<>();

          for (int row = 0; row < model.getRowCount(); row++) {
            String name = (String) model.getValueAt(row, 0);
            String value = (String) model.getValueAt(row, 1);

            if (!name.isBlank() && !value.isBlank()) {
              headers.put(name, value);
            }
          }

          OpenHTTPClientApplication.selectedRequest.setHeaders(headers);
          OpenHTTPClientApplication.saveWorkspace();
        });
  }

  public void configureRequestBodyInputPanel() {
    requestBodyInputPanel.removeAll();

    requestBodyInputPanel.setLayout(new BorderLayout());
    requestBodyInputPanel.add(requestBodyTypeComboBox, BorderLayout.NORTH);

    if (Objects.equals(requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.MULTIPART_FORM)) {
      ComponentUtil.configureComponent(requestBodyMultipartFormScrollPane);
      requestBodyInputPanel.add(requestBodyMultipartFormScrollPane, BorderLayout.CENTER);

      JPanel buttonPanel = new JPanel();
      ComponentUtil.configureComponent(requestBodyMultipartFormAddButton);
      ComponentUtil.configureComponent(requestBodyMultipartFormRemoveButton);
      buttonPanel.add(requestBodyMultipartFormAddButton);
      buttonPanel.add(requestBodyMultipartFormRemoveButton);
      requestBodyInputPanel.add(buttonPanel, BorderLayout.SOUTH);
    } else if (Objects.equals(
        requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.FORM_URL_ENCODED)) {
      ComponentUtil.configureComponent(requestBodyFormURLEncodedScrollPane);
      requestBodyInputPanel.add(requestBodyFormURLEncodedScrollPane, BorderLayout.CENTER);

      JPanel buttonPanel = new JPanel();
      ComponentUtil.configureComponent(requestBodyFormURLEncodedAddButton);
      ComponentUtil.configureComponent(requestBodyFormURLEncodedRemoveButton);
      buttonPanel.add(requestBodyFormURLEncodedAddButton);
      buttonPanel.add(requestBodyFormURLEncodedRemoveButton);
      requestBodyInputPanel.add(buttonPanel, BorderLayout.SOUTH);
    } else if (Objects.equals(
        requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.RAW_JSON)) {
      ComponentUtil.configureComponent(requestBodyTextArea);
      requestBodyTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JSON);
      requestBodyInputPanel.add(requestBodyTextAreaScrollPane, BorderLayout.CENTER);
    } else if (Objects.equals(requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.RAW_XML)) {
      ComponentUtil.configureComponent(requestBodyTextArea);
      requestBodyTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_XML);
      requestBodyInputPanel.add(requestBodyTextAreaScrollPane, BorderLayout.CENTER);
    } else if (Objects.equals(
        requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.RAW_TEXT)) {
      ComponentUtil.configureComponent(requestBodyTextArea);
      requestBodyTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
      requestBodyInputPanel.add(requestBodyTextAreaScrollPane, BorderLayout.CENTER);
    } else if (Objects.equals(
        requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.RAW_HTML)) {
      ComponentUtil.configureComponent(requestBodyTextArea);
      requestBodyTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_HTML);
      requestBodyInputPanel.add(requestBodyTextAreaScrollPane, BorderLayout.CENTER);
    } else if (Objects.equals(
        requestBodyTypeComboBox.getSelectedItem(), RequestBodyType.RAW_JAVASCRIPT)) {
      ComponentUtil.configureComponent(requestBodyTextArea);
      requestBodyTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
      requestBodyInputPanel.add(requestBodyTextAreaScrollPane, BorderLayout.CENTER);
    }

    requestBodyInputPanel.revalidate();
    requestBodyInputPanel.repaint();

    // save update to disk
    if (OpenHTTPClientApplication.selectedRequest != null) {
      OpenHTTPClientApplication.selectedRequest.setBodyType(
          (RequestBodyType) requestBodyTypeComboBox.getSelectedItem());
    }
    OpenHTTPClientApplication.saveWorkspace();
  }

  public void configureParametersInputPanel() {
    parametersInputPanel.setLayout(new GridLayout(2, 1));

    JPanel queryPanel = new JPanel(new BorderLayout());
    parametersQueryScrollPane.setBorder(BorderFactory.createTitledBorder("Query Parameters"));
    queryPanel.add(parametersQueryScrollPane, BorderLayout.CENTER);
    JPanel queryButtonPanel = new JPanel();
    queryButtonPanel.add(parametersQueryAddButton);
    queryButtonPanel.add(parametersQueryRemoveButton);
    queryPanel.add(queryButtonPanel, BorderLayout.SOUTH);

    JPanel pathPanel = new JPanel(new BorderLayout());
    parametersPathScrollPane.setBorder(BorderFactory.createTitledBorder("Path Parameters"));
    pathPanel.add(parametersPathScrollPane, BorderLayout.CENTER);
    JPanel pathButtonPanel = new JPanel();
    pathButtonPanel.add(parametersPathAddButton);
    pathButtonPanel.add(parametersPathRemoveButton);
    pathPanel.add(pathButtonPanel, BorderLayout.SOUTH);

    parametersInputPanel.add(queryPanel);
    parametersInputPanel.add(pathPanel);
  }

  public void configureSettingsInputPanel() {
    settingsInputPanel.setLayout(new GridBagLayout());

    ((AbstractDocument) settingsTimeoutTextField.getDocument())
        .setDocumentFilter(new IntegerDocumentFilter());

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 10, 5, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1; // expands horizontally
    gbc.weighty = 0; // does not take vertical space
    gbc.anchor = GridBagConstraints.NORTH;

    gbc.gridx = 0;
    gbc.gridy = 0;
    settingsInputPanel.add(settingsTimeoutLabel, gbc);
    gbc.gridx = 1;
    settingsInputPanel.add(settingsTimeoutTextField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 1;
    settingsInputPanel.add(settingsFollowRedirectsLabel, gbc);
    gbc.gridx = 1;
    settingsInputPanel.add(settingsFollowRedirectsComboBox, gbc);
  }

  public void enableDisableInputPanelIfRequestNull() {
    boolean enabled = OpenHTTPClientApplication.selectedRequest != null;
    ComponentUtil.setContainerEnabled(this, enabled);
  }

  public void showRequestDetails(RequestModel request) {
    OpenHTTPClientApplication.selectedRequest = request;
    enableDisableInputPanelIfRequestNull();

    if (OpenHTTPClientApplication.selectedRequest != null) {
      // populate request information to ui components
      methodComboBox.setSelectedItem(OpenHTTPClientApplication.selectedRequest.getMethod());

      // populate authorization information
      AuthorizationScheme selectedRequestAuthorizationScheme =
          OpenHTTPClientApplication.selectedRequest.getAuthorization().getScheme();
      switch (selectedRequestAuthorizationScheme) {
        case BEARER_TOKEN -> authorizationBearerTokenTokenPasswordField.setText(
            ((BearerTokenAuthorization)
                    OpenHTTPClientApplication.selectedRequest.getAuthorization())
                .getToken());
        case BASIC_AUTH -> {
          authorizationBasicAuthUsernameTextField.setText(
              ((BasicAuthorization) OpenHTTPClientApplication.selectedRequest.getAuthorization())
                  .getUsername());
          authorizationBasicAuthPasswordPasswordField.setText(
              ((BasicAuthorization) OpenHTTPClientApplication.selectedRequest.getAuthorization())
                  .getPassword());
        }
        case API_KEY -> {
          authorizationAPIKeyKeyLabel.setText(
              ((ApiKeyAuthorization) OpenHTTPClientApplication.selectedRequest.getAuthorization())
                  .getKey());
          authorizationAPIKeyValueLabel.setText(
              ((ApiKeyAuthorization) OpenHTTPClientApplication.selectedRequest.getAuthorization())
                  .getValue());
          authorizationAPIKeyAddToComboBox.setSelectedItem(
              ((ApiKeyAuthorization) OpenHTTPClientApplication.selectedRequest.getAuthorization())
                  .getLocation());
        }
      }
      authorizationMethodComboBox.setSelectedItem(selectedRequestAuthorizationScheme);

      // populate variables
      DefaultTableModel variablesTableModel = (DefaultTableModel) variablesTable.getModel();
      variablesTableModel.setRowCount(0);
      for (Map.Entry<String, String> variable :
          OpenHTTPClientApplication.selectedRequest.getVariables().entrySet()) {
        variablesTableModel.addRow(new String[] {variable.getKey(), variable.getValue()});
      }

      // populate headers
      DefaultTableModel headersTableModel = (DefaultTableModel) headersTable.getModel();
      headersTableModel.setRowCount(0);
      for (Map.Entry<String, String> header :
          OpenHTTPClientApplication.selectedRequest.getHeaders().entrySet()) {
        headersTableModel.addRow(new String[] {header.getKey(), header.getValue()});
      }

      // populate body
      RequestBodyType selectedRequestBodyType =
          OpenHTTPClientApplication.selectedRequest.getBodyType();
      switch (selectedRequestBodyType) {
        case MULTIPART_FORM -> {
          DefaultTableModel multipartFormTableModel =
              (DefaultTableModel) requestBodyMultipartFormTable.getModel();
          multipartFormTableModel.setRowCount(0);
          for (String line : OpenHTTPClientApplication.selectedRequest.getBody().split("\\R")) {
            if (line.trim().isEmpty()) {
              continue;
            }
            String[] columns = line.split(",", -1);
            multipartFormTableModel.addRow(columns);
          }
        }
        case FORM_URL_ENCODED -> {
          DefaultTableModel formUrlEncodedTableModel =
              (DefaultTableModel) requestBodyFormURLEncodedTable.getModel();
          formUrlEncodedTableModel.setRowCount(0);
          for (String line : OpenHTTPClientApplication.selectedRequest.getBody().split("\\R")) {
            if (line.trim().isEmpty()) {
              continue;
            }
            String[] columns = line.split(",", -1);
            formUrlEncodedTableModel.addRow(columns);
          }
        }
        case RAW_JSON, RAW_XML, RAW_TEXT, RAW_HTML, RAW_JAVASCRIPT -> requestBodyTextArea.setText(
            OpenHTTPClientApplication.selectedRequest.getBody());
      }
      requestBodyTypeComboBox.setSelectedItem(selectedRequestBodyType);

      // populate path parameters
      DefaultTableModel pathVariablesTableModel =
          (DefaultTableModel) parametersPathTable.getModel();
      pathVariablesTableModel.setRowCount(0);
      for (Map.Entry<String, String> pathVariable :
          OpenHTTPClientApplication.selectedRequest.getPathParameters().entrySet()) {
        pathVariablesTableModel.addRow(
            new String[] {pathVariable.getKey(), pathVariable.getValue()});
      }

      // populate URL and query parameters
      urlTextField.setText(
          OpenHTTPClientApplication.selectedRequest.getUrl()
              + RequestUtils.buildQueryString(
                  OpenHTTPClientApplication.selectedRequest.getQueryParameters()));
      setUrlInfo();

      // populate request settings
      settingsTimeoutTextField.setText(
          String.valueOf(
              OpenHTTPClientApplication.selectedRequest.getRequestSettings().getTimeout()));
      settingsFollowRedirectsComboBox.setSelectedItem(
          OpenHTTPClientApplication.selectedRequest
              .getRequestSettings()
              .isAutomaticallyFollowRedirects());
    }
  }

  public static LinkedHashMap<String, String> parseQueryParams(String url) {
    LinkedHashMap<String, String> params = new LinkedHashMap<>();

    int questionMarkIndex = url.indexOf('?');
    if (questionMarkIndex == -1) {
      return params;
    }

    String query = url.substring(questionMarkIndex + 1);

    for (String pair : query.split("&")) {
      if (pair.isBlank()) continue;

      String[] parts = pair.split("=", 2);

      String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
      String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";

      params.put(key, value);
    }

    return params;
  }
}
