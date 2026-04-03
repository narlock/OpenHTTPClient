package com.narlock.model.request;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.request.authorization.Authorization;
import com.narlock.model.request.authorization.InheritGroupAuthorization;
import com.narlock.util.FatalErrorPane;
import com.narlock.util.Log;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Request directory model that represents a directory
 *
 * @author narlock
 */
public class RequestDirectory {
  private String name;
  @JsonBackReference private RequestDirectory parentDirectory;
  @JsonManagedReference private List<RequestDirectory> directories;
  @JsonManagedReference // prevents circular reference
  private List<RequestModel> requests;
  private Map<String, String> variables;
  private Authorization authorization;

  /** Denotes whether the directory is expanded or not, defaults to true */
  private boolean expanded;

  public RequestDirectory() {}

  public RequestDirectory(String name) {
    this.name = name;
    this.parentDirectory = null;
    this.directories = new ArrayList<>();
    this.requests = new ArrayList<>();
    this.variables = new HashMap<>();
    this.authorization = new InheritGroupAuthorization();
    this.expanded = true;
  }

  public RequestDirectory(String name, RequestDirectory parentDirectory) {
    this.name = name;
    this.parentDirectory = parentDirectory;
    this.directories = new ArrayList<>();
    this.requests = new ArrayList<>();
    this.variables = new HashMap<>();
    this.authorization = new InheritGroupAuthorization();
    this.expanded = true;
  }

  public RequestDirectory(
      String name,
      RequestDirectory parentDirectory,
      List<RequestDirectory> directories,
      List<RequestModel> requests,
      Map<String, String> variables,
      Authorization authorization,
      boolean expanded) {
    this.name = name;
    this.parentDirectory = parentDirectory;
    this.directories = directories;
    this.requests = requests;
    this.variables = variables;
    this.authorization = authorization;
    this.expanded = expanded;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public RequestDirectory getParentDirectory() {
    return parentDirectory;
  }

  public void setParentDirectory(RequestDirectory parentDirectory) {
    this.parentDirectory = parentDirectory;
  }

  public List<RequestDirectory> getDirectories() {
    return directories;
  }

  public void setDirectories(List<RequestDirectory> directories) {
    this.directories = directories;
  }

  public List<RequestModel> getRequests() {
    return requests;
  }

  public void setRequests(List<RequestModel> requests) {
    this.requests = requests;
  }

  public Map<String, String> getVariables() {
    return variables;
  }

  public void setVariables(Map<String, String> variables) {
    this.variables = variables;
  }

  public Authorization getAuthorization() {
    return authorization;
  }

  public void setAuthorization(Authorization authorization) {
    this.authorization = authorization;
  }

  public boolean isExpanded() {
    return expanded;
  }

  public void setExpanded(boolean expanded) {
    this.expanded = expanded;
  }

  public static RequestDirectory createDefaultWorkspace() {
    RequestDirectory defaultWorkspace = new RequestDirectory("default-workspace");
    RequestModel requestModel = new RequestModel("Get Example Page", defaultWorkspace);
    requestModel.setMethod(HttpMethod.GET);
    requestModel.setUrl("https://www.narlock.dev");
    defaultWorkspace.getRequests().add(requestModel);
    return defaultWorkspace;
  }

  public static RequestDirectory loadWorkspace(String path) {
    File file = new File(path);
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

    try {
      if (file.exists()) {
        RequestDirectory workspace = objectMapper.readValue(file, RequestDirectory.class);
        return workspace;
      } else {
        // Create default workspace
        RequestDirectory defaultWorkspace = createDefaultWorkspace();

        // Write default workspace file to disk
        objectMapper.writeValue(file, defaultWorkspace);

        return defaultWorkspace;
      }
    } catch (IOException e) {
      try {
        e.printStackTrace();
        // handle unexpected error by reverting to default
        Log.warn(
            "RequestDirectory.loadWorkspace",
            "Unable to parse RequestDirectory at path " + path + ". Reverting to default");

        // Create default workspace
        RequestDirectory defaultWorkspace = createDefaultWorkspace();

        // Write default workspace file to disk
        objectMapper.writeValue(file, defaultWorkspace);

        return defaultWorkspace;
      } catch (IOException e2) {
        e2.printStackTrace();
      }

      FatalErrorPane.unexpected("RD1");
      throw new RuntimeException("Fatal error: unable to read/write workspace");
    }
  }

  public static boolean saveWorkspace(RequestDirectory workspace) {
    File file = new File(OpenHTTPClientApplication.settings.getCurrentWorkspacePath());
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

    try {
      objectMapper.writeValue(file, workspace);
      Log.debug("RequestDirectory.saveWorkspace", "Workspace saved successfully!");
      return true;
    } catch (IOException e) {
      e.printStackTrace();
    }

    FatalErrorPane.unexpected("RD2");
    return false;
  }
}
