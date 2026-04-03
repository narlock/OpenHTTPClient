package com.narlock.ui;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.request.RequestDirectory;
import com.narlock.model.request.RequestModel;
import com.narlock.ui.component.RequestDirectoryOptionPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Enumeration;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.*;

/**
 * Left side panel of the application. Displays information related to the Explorer.
 *
 * @author narlock
 */
public class ExplorerPanel extends JTabbedPane {
  // explorer workspace panel
  public static DefaultTreeModel explorerWorkspaceTreeModel;
  public static DefaultMutableTreeNode explorerWorkspaceTreeNode;
  public static JTree explorerWorkspaceTree;

  // explorer history panel
  public static DefaultListModel<RequestModel> explorerHistoryListModel = new DefaultListModel<>();
  public static JList<RequestModel> explorerHistoryRequestList =
      new JList<>(explorerHistoryListModel);
  private final JScrollPane explorerHistoryScrollPane = new JScrollPane(explorerHistoryRequestList);

  public ExplorerPanel() {
    configureExplorerWorkspacePanel();
    configureExplorerHistoryPanel();

    addTab("Workspace", new JScrollPane(explorerWorkspaceTree));
    addTab("History", explorerHistoryScrollPane);
  }

  public void configureExplorerWorkspacePanel() {
    explorerWorkspaceTreeNode = new DefaultMutableTreeNode(OpenHTTPClientApplication.workspace);
    explorerWorkspaceTreeModel = new DefaultTreeModel(explorerWorkspaceTreeNode);
    explorerWorkspaceTree = new JTree(explorerWorkspaceTreeModel);
    populateTreeNodes(explorerWorkspaceTreeNode, OpenHTTPClientApplication.workspace);
    explorerWorkspaceTree.setSelectionRow(
        0); // selects the root (workspace directory) as selected by default. This allows us to be
    // able to right-click and add things from root without needing to select the root when
    // program starts

    explorerWorkspaceTree.setRootVisible(true);
    explorerWorkspaceTree.setShowsRootHandles(true);
    explorerWorkspaceTree.expandPath(new TreePath(explorerWorkspaceTreeNode.getPath()));

    configureTreeRenderer();
    configureContextMenu();
    configureTreeSelectionListener();
    configureTreeExpansionListener();

    // expands directories based on how they were left previously
    expandAllNodes(explorerWorkspaceTree);
  }

  private void populateTreeNodes(DefaultMutableTreeNode parentNode, RequestDirectory dir) {
    // Add directories
    for (RequestDirectory childDir : dir.getDirectories()) {
      DefaultMutableTreeNode dirNode = new DefaultMutableTreeNode(childDir);
      parentNode.add(dirNode);
      populateTreeNodes(dirNode, childDir); // recursive
    }

    // Add requests
    for (RequestModel req : dir.getRequests()) {
      DefaultMutableTreeNode reqNode = new DefaultMutableTreeNode(req);
      parentNode.add(reqNode);
    }
  }

  private void expandAllNodes(JTree tree) {
    DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();

    Enumeration<?> e = root.depthFirstEnumeration();
    while (e.hasMoreElements()) {
      DefaultMutableTreeNode node = (DefaultMutableTreeNode) e.nextElement();

      if (node.getUserObject() instanceof RequestDirectory dir && dir.isExpanded()) {
        tree.expandPath(new TreePath(node.getPath()));
      }
    }
  }

  public void configureTreeRenderer() {
    explorerWorkspaceTree.setCellRenderer(
        new TreeCellRenderer() {
          private final DefaultTreeCellRenderer defaultRenderer = new DefaultTreeCellRenderer();

          @Override
          public Component getTreeCellRendererComponent(
              JTree tree,
              Object value,
              boolean selected,
              boolean expanded,
              boolean leaf,
              int row,
              boolean hasFocus) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
            Object obj = node.getUserObject();

            // Render of Workspace Directory
            if (obj instanceof RequestDirectory dir) {
              DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
              Component comp =
                  renderer.getTreeCellRendererComponent(
                      tree, dir.getName(), selected, expanded, leaf, row, hasFocus);

              Icon folderIcon = UIManager.getIcon("FileView.directoryIcon");
              renderer.setOpenIcon(folderIcon);
              renderer.setClosedIcon(folderIcon);

              return comp;
            }

            // Render of HTTP requests
            if (obj instanceof RequestModel req) {
              JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
              panel.setOpaque(true);

              JLabel methodLabel = new JLabel(req.getMethod().name());
              methodLabel.setFont(methodLabel.getFont().deriveFont(Font.BOLD));
              methodLabel.setForeground(req.getMethod().getColor());

              JLabel nameLabel = new JLabel(req.getName());
              nameLabel.setForeground(Color.BLACK);

              panel.add(methodLabel);
              panel.add(nameLabel);

              if (selected) {
                panel.setBackground(UIManager.getColor("Tree.selectionBackground"));
              } else {
                panel.setBackground(UIManager.getColor("Tree.textBackground"));
              }

              return panel;
            }

            // Fallback
            return defaultRenderer.getTreeCellRendererComponent(
                tree, value, selected, expanded, leaf, row, hasFocus);
          }
        });

    explorerWorkspaceTree.addTreeWillExpandListener(
        new TreeWillExpandListener() {
          @Override
          public void treeWillExpand(TreeExpansionEvent treeExpansionEvent)
              throws ExpandVetoException {}

          @Override
          public void treeWillCollapse(TreeExpansionEvent treeExpansionEvent)
              throws ExpandVetoException {
            TreePath path = treeExpansionEvent.getPath();
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();

            if (node == explorerWorkspaceTreeNode) {
              throw new ExpandVetoException(
                  treeExpansionEvent); // prevent collapse of root workspace node
            }
          }
        });
  }

  public void configureContextMenu() {
    JPopupMenu popupMenu = new JPopupMenu();
    JMenuItem newRequestMenuItem = new JMenuItem("New HTTP Request");
    JMenuItem newDirectoryMenuItem = new JMenuItem("New Request Group");
    JMenuItem groupSettingsMenuItem = new JMenuItem("Group Options");
    JMenuItem renameMenuItem = new JMenuItem("Rename");
    JMenuItem deleteMenuItem = new JMenuItem("Delete");
    popupMenu.add(newRequestMenuItem);
    popupMenu.add(newDirectoryMenuItem);
    popupMenu.addSeparator();
    popupMenu.add(groupSettingsMenuItem);
    popupMenu.add(renameMenuItem);
    popupMenu.addSeparator();
    popupMenu.add(deleteMenuItem);

    explorerWorkspaceTree.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isRightMouseButton(e)) {
              TreePath path = explorerWorkspaceTree.getPathForLocation(e.getX(), e.getY());
              if (path != null) explorerWorkspaceTree.setSelectionPath(path);

              DefaultMutableTreeNode node = getSelectedNode();
              if (node == null) return;

              Object obj = node.getUserObject();
              boolean isDirectory = obj instanceof RequestDirectory;
              boolean isRequest = obj instanceof RequestModel;
              boolean isRoot = node == explorerWorkspaceTreeNode;

              if (isRoot) {
                groupSettingsMenuItem.setText("Workspace Options");
              } else {
                groupSettingsMenuItem.setText("Group Options");
              }

              // Only directories can have children
              newDirectoryMenuItem.setEnabled(isDirectory);
              newRequestMenuItem.setEnabled(isDirectory);

              // Requests will disable the Group options button
              groupSettingsMenuItem.setEnabled(!isRequest);

              // Cannot delete or rename root
              deleteMenuItem.setEnabled(!isRoot);
              renameMenuItem.setEnabled(!isRoot);

              popupMenu.show(explorerWorkspaceTree, e.getX(), e.getY());
            }
          }
        });

    newRequestMenuItem.addActionListener(e -> handleNewRequestDialog());
    newDirectoryMenuItem.addActionListener(e -> handleNewDirectoryDialog());
    groupSettingsMenuItem.addActionListener(e -> handleGroupSettings());
    renameMenuItem.addActionListener(e -> handleRenameDialog());
    deleteMenuItem.addActionListener(e -> handleDeleteDialog());
  }

  private void handleNewRequestDialog() {
    DefaultMutableTreeNode parentNode = getSelectedNode(); // parent node of new request
    // should not be able to create a request within a request, only a request directory
    if (!(parentNode.getUserObject() instanceof RequestDirectory parentDir)) return;

    RequestModel newRequest = new RequestModel(parentDir);
    parentDir.getRequests().add(newRequest);
    explorerWorkspaceTreeModel.insertNodeInto(
        new DefaultMutableTreeNode(newRequest), parentNode, parentNode.getChildCount());
    OpenHTTPClientApplication.saveWorkspace();
  }

  private void handleNewDirectoryDialog() {
    DefaultMutableTreeNode parentNode = getSelectedNode(); // parent node of new directory
    // should not be able to create a directory within a request, only a request directory
    if (!(parentNode.getUserObject() instanceof RequestDirectory parentDir)) return;

    String newDirectoryName =
        JOptionPane.showInputDialog(OpenHTTPClientApplication.frame, "Directory Name:");
    if (newDirectoryName == null || newDirectoryName.isBlank()) return;

    RequestDirectory newDirectory = new RequestDirectory(newDirectoryName.trim());
    newDirectory.setParentDirectory(parentDir);
    parentDir.getDirectories().add(newDirectory);

    explorerWorkspaceTreeModel.insertNodeInto(
        new DefaultMutableTreeNode(newDirectory), parentNode, parentNode.getChildCount());
    OpenHTTPClientApplication.saveWorkspace();
  }

  private void handleGroupSettings() {
    DefaultMutableTreeNode node = getSelectedNode();

    if (node.getUserObject() instanceof RequestDirectory requestDirectory) {
      JOptionPane.showMessageDialog(
          OpenHTTPClientApplication.frame,
          new RequestDirectoryOptionPanel(requestDirectory),
          "Settings for " + requestDirectory.getName(),
          JOptionPane.PLAIN_MESSAGE);
    }
  }

  private void handleRenameDialog() {
    DefaultMutableTreeNode node = getSelectedNode();
    // return if node is null, or it is the root node (cannot rename root node)
    if (node == null || node == explorerWorkspaceTreeNode) return;

    String newName = JOptionPane.showInputDialog(OpenHTTPClientApplication.frame, "New Name:");

    if (node.getUserObject() instanceof RequestDirectory directory) {
      directory.setName(newName);
    } else if (node.getUserObject() instanceof RequestModel request) {
      request.setName(newName);
    }

    explorerWorkspaceTreeModel.nodeChanged(node); // fixes sizing issues on rename
    OpenHTTPClientApplication.saveWorkspace();
  }

  /** Handles if a change happens to current node, it will call nodeChanged */
  public static void handleChange() {
    DefaultMutableTreeNode node = getSelectedNode();
    if (node == null || node == explorerWorkspaceTreeNode) return;

    explorerWorkspaceTreeModel.nodeChanged(node); // fixes sizing issues on rename
    OpenHTTPClientApplication.saveWorkspace();
  }

  private void handleDeleteDialog() {
    DefaultMutableTreeNode node = getSelectedNode();
    // return if node is null, or it is the root node (cannot delete root node)
    if (node == null || node == explorerWorkspaceTreeNode) return;

    // dialog for are you sure to delete
    int choice =
        JOptionPane.showConfirmDialog(
            OpenHTTPClientApplication.frame,
            "Are you sure you want to delete?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION);
    if (choice != JOptionPane.YES_OPTION) return;

    // delete
    DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) node.getParent();

    if (parentNode.getUserObject() instanceof RequestDirectory parentDir) {
      Object obj = node.getUserObject();
      if (obj instanceof RequestDirectory dir) parentDir.getDirectories().remove(dir);
      if (obj instanceof RequestModel req) parentDir.getRequests().remove(req);
    }

    explorerWorkspaceTreeModel.removeNodeFromParent(node);
    OpenHTTPClientApplication.saveWorkspace();
  }

  private static DefaultMutableTreeNode getSelectedNode() {
    TreePath path = explorerWorkspaceTree.getSelectionPath();
    if (path == null) return null;
    return (DefaultMutableTreeNode) path.getLastPathComponent();
  }

  private void configureTreeSelectionListener() {
    explorerWorkspaceTree.addTreeSelectionListener(
        (TreeSelectionEvent e) -> {
          DefaultMutableTreeNode node = getSelectedNode();
          if (node == null) return;

          Object obj = node.getUserObject();

          if (obj instanceof RequestModel req) {
            OpenHTTPClientApplication.inputPanel.showRequestDetails(req);
          } else {
            OpenHTTPClientApplication.selectedRequest = null;
            OpenHTTPClientApplication.inputPanel.enableDisableInputPanelIfRequestNull();
          }
        });
  }

  public void configureTreeExpansionListener() {
    explorerWorkspaceTree.addTreeExpansionListener(
        new TreeExpansionListener() {
          @Override
          public void treeExpanded(TreeExpansionEvent treeExpansionEvent) {
            DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) treeExpansionEvent.getPath().getLastPathComponent();

            if (node.getUserObject() instanceof RequestDirectory dir) {
              dir.setExpanded(true);
            }

            OpenHTTPClientApplication.saveWorkspace();
          }

          @Override
          public void treeCollapsed(TreeExpansionEvent treeExpansionEvent) {
            DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) treeExpansionEvent.getPath().getLastPathComponent();

            if (node.getUserObject() instanceof RequestDirectory dir) {
              dir.setExpanded(false);
            }

            OpenHTTPClientApplication.saveWorkspace();
          }
        });
  }

  public void configureExplorerHistoryPanel() {
    configureExplorerHistoryRequestListCellRenderer();
    explorerHistoryRequestList.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            // handles selecting from history
            RequestModel request = explorerHistoryRequestList.getSelectedValue();
            if (request != null) {
              OpenHTTPClientApplication.selectedRequest = request;
              OpenHTTPClientApplication.inputPanel.showRequestDetails(request);
            }
          }
        });
  }

  public void configureExplorerHistoryRequestListCellRenderer() {
    explorerHistoryRequestList.setCellRenderer(
        (list, requestModel, index, isSelected, cellHasFocus) -> {
          JPanel panel = new JPanel();
          panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
          panel.setBorder(new EmptyBorder(8, 10, 8, 10));

          JLabel methodLabel = new JLabel(requestModel.getMethod().name());
          methodLabel.setFont(methodLabel.getFont().deriveFont(Font.BOLD));
          methodLabel.setForeground(requestModel.getMethod().getColor());

          JLabel urlLabel =
              new JLabel(
                  requestModel
                      .getUrl()); // might have to check this with variables, parameter, etc.
          urlLabel.setFont(urlLabel.getFont().deriveFont(12F));

          panel.add(methodLabel);
          panel.add(Box.createVerticalStrut(4));
          panel.add(urlLabel);

          if (isSelected) {
            panel.setBackground(list.getSelectionBackground());
          } else {
            panel.setBackground(Color.WHITE);
          }

          panel.setOpaque(true);
          return panel;
        });
  }

  // METHODS TO HELP WITH UPDATING WORKSPACE TREE

  //  public static void refreshTreeNode(RequestModel target) {
  //    DefaultMutableTreeNode node = findNode(explorerWorkspaceTreeNode, target);
  //    if(node != null) {
  //      explorerWorkspaceTreeModel.nodeChanged(node);
  //    }
  //  }
  //
  //  private static DefaultMutableTreeNode findNode(DefaultMutableTreeNode root, RequestModel
  // target) {
  //    if (root.getUserObject() == target) return root;
  //
  //    for (int i = 0; i < root.getChildCount(); i++) {
  //      DefaultMutableTreeNode child = (DefaultMutableTreeNode) root.getChildAt(i);
  //      DefaultMutableTreeNode result = findNode(child, target);
  //      if (result != null) return result;
  //    }
  //    return null;
  //  }
}
