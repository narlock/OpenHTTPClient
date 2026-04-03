package com.narlock.ui;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.narlock.util.Log;
import com.narlock.util.ResponseUtils;
import java.awt.*;
import java.net.http.HttpResponse;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rtextarea.RTextScrollPane;

/**
 * The panel that will appear below the Input panel. This panel serves the purpose of displaying the
 * HTTP request output. The output can be displayed as "format", which will format the response
 * (typically used for XML or JSON responses), "raw" response (unformatted, providing all HTTP
 * details), and also "render", which will utilize JavaFX's WebView to render the page inside the
 * output panel.
 *
 * @author narlock
 */
public class OutputPanel extends JPanel {
  private final String[] responsePreviewStyles =
      new String[] {"JSON", "HTML", "XML", "JavaScript", "Raw"};

  // response status and duration labels
  private final JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
  private final JLabel responseHttpStatusCodeLabel = new JLabel();
  private final JLabel responseDurationLabel = new JLabel();

  // response tabbed pane
  private final JTabbedPane responseOptionsTabbedPane = new JTabbedPane();

  // response content panel
  private final JPanel responseContentPanel = new JPanel();
  private final JComboBox<String> responsePreviewStyleComboBox =
      new JComboBox<>(responsePreviewStyles);
  private final JButton responseContentCopyClipboardButton =
      new JButton("Copy Response to Clipboard");
  private final JButton responseContentDownloadButton = new JButton("Save Response as File");
  private final RSyntaxTextArea responsePreviewTextArea = new RSyntaxTextArea(20, 60);
  private final RTextScrollPane responsePreviewScrollPane =
      new RTextScrollPane(responsePreviewTextArea);

  // response headers panel
  private final JPanel responseHeadersPanel = new JPanel();
  private final JTable responseHeadersTable =
      new JTable(new DefaultTableModel(new Object[] {"Name", "Value"}, 0));
  private final JScrollPane responseHeadersScrollPane = new JScrollPane(responseHeadersTable);

  // web preview panel
  private final JFXPanel responseWebPreviewPanel = new JFXPanel();

  public OutputPanel() {
    setLayout(new BorderLayout());
    configureTopPanel();
    configureTabbedPane();
    configureActions();
  }

  public void configureTopPanel() {
    topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    topPanel.add(responseHttpStatusCodeLabel);
    topPanel.add(responseDurationLabel);

    add(topPanel, BorderLayout.NORTH);
  }

  public void configureTabbedPane() {
    configureResponseContentPanel();
    configureResponseHeadersPanel();

    // add panes
    responseOptionsTabbedPane.addTab("Response", responseContentPanel);
    responseOptionsTabbedPane.addTab("Headers", responseHeadersPanel);
    responseOptionsTabbedPane.addTab("Web Preview", responseWebPreviewPanel);

    add(responseOptionsTabbedPane, BorderLayout.CENTER);
  }

  public void configureResponseContentPanel() {
    responseContentPanel.setLayout(new BorderLayout());
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    topPanel.add(responsePreviewStyleComboBox);
    topPanel.add(responseContentCopyClipboardButton);
    topPanel.add(responseContentDownloadButton);
    responseContentPanel.add(topPanel, BorderLayout.NORTH);
    responsePreviewTextArea.setEditable(false);
    responseContentPanel.add(responsePreviewScrollPane, BorderLayout.CENTER);
  }

  public void configureResponseHeadersPanel() {
    responseHeadersPanel.setLayout(new BorderLayout());
    responseHeadersScrollPane.setBorder(BorderFactory.createTitledBorder("Headers"));
    responseHeadersPanel.add(responseHeadersScrollPane, BorderLayout.CENTER);
  }

  public void configureActions() {
    responsePreviewStyleComboBox.addActionListener(
        e -> {
          String selectedItem = (String) responsePreviewStyleComboBox.getSelectedItem();
          if (selectedItem == null) {
            responsePreviewTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
            return;
          }

          if (selectedItem.equals("JSON")) {
            responsePreviewTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JSON);
          } else if (selectedItem.equals("HTML")) {
            responsePreviewTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_HTML);
          } else if (selectedItem.equals("XML")) {
            responsePreviewTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_XML);
          } else if (selectedItem.equals("JavaScript")) {
            responsePreviewTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
          } else {
            responsePreviewTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
          }
        });
  }

  public void displayResponse(HttpResponse<String> response, long durationInMs) {
    // populate status code label and duration
    responseHttpStatusCodeLabel.setText(
        response.statusCode()
            + " "
            + ResponseUtils.getResponseTextFromStatusCode(response.statusCode()));
    responseDurationLabel.setText(durationInMs + " ms");

    // set response preview style combo box based on content type
    String responseBodyContentType = response.headers().firstValue("Content-Type").orElse(null);
    responsePreviewStyleComboBox.setSelectedItem(
        ResponseUtils.getResponsePreviewStyleFromContentType(responseBodyContentType));
    try {
      String responseBodyString =
          ResponseUtils.getResponseBodyPrettyPrintByContentType(
              responseBodyContentType, response.body());
      responsePreviewTextArea.setText(responseBodyString);
    } catch (JsonProcessingException e) {
      Log.warn(
          "OutputPanel.displayResponse",
          "Exception occurred when retrieving pretty printed response: " + e);
      responsePreviewTextArea.setText(response.body());
    }

    // ensures response shows first character instead of scrolling to the end by default
    if (responsePreviewTextArea.getDocument().getLength() > 0) {
      responsePreviewTextArea.setCaretPosition(0);
    }

    // populate headers
    DefaultTableModel headersTableModel = (DefaultTableModel) responseHeadersTable.getModel();
    headersTableModel.setRowCount(0);
    response
        .headers()
        .map()
        .forEach(
            (name, values) -> {
              if (values.size() == 1) {
                headersTableModel.addRow(new Object[] {name, values.get(0)});
              } else {
                headersTableModel.addRow(new Object[] {name, values});
              }
            });

    // set web preview panel to show response
    configureResponseWebPreviewPanel(response);
  }

  public void configureResponseWebPreviewPanel(HttpResponse<String> response) {
    Platform.runLater(
        () -> {
          WebView webView = new WebView();
          webView.getEngine().loadContent(response.body(), "text/html");
          responseWebPreviewPanel.setScene(new Scene(webView));
        });
  }
}
