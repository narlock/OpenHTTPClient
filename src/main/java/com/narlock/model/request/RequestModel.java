package com.narlock.model.request;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.narlock.model.request.authorization.Authorization;
import com.narlock.model.request.authorization.InheritGroupAuthorization;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Model that represents an HTTP request
 *
 * @author narlock
 */
public class RequestModel {
  private String name;
  @JsonBackReference // prevents circular reference
  private RequestDirectory parentDirectory; // prevents long tree searches if child knows parent
  private HttpMethod method;
  private String url;
  private Authorization authorization;
  private Map<String, String> variables;
  private Map<String, String> pathParameters;
  private LinkedHashMap<String, String> queryParameters;
  private Map<String, String> headers;
  private RequestBodyType bodyType;
  private String body;
  private RequestSettings requestSettings;

  public RequestModel() {}

  public RequestModel(RequestDirectory parentDirectory) {
    this.name = "New Request";
    this.method = HttpMethod.GET;
    this.url = "";
    this.parentDirectory = parentDirectory;
    this.authorization = new InheritGroupAuthorization();
    this.variables = new HashMap<>();
    this.pathParameters = new HashMap<>();
    this.queryParameters = new LinkedHashMap<>();
    this.headers = new HashMap<>();
    this.bodyType = RequestBodyType.NO_BODY;
    this.body = "";
    this.requestSettings = new RequestSettings();
  }

  public RequestModel(String name, RequestDirectory parentDirectory) {
    this.name = name;
    this.method = HttpMethod.GET;
    this.url = "";
    this.parentDirectory = parentDirectory;
    this.authorization = new InheritGroupAuthorization();
    this.variables = new HashMap<>();
    this.pathParameters = new HashMap<>();
    this.queryParameters = new LinkedHashMap<>();
    this.headers = new HashMap<>();
    this.bodyType = RequestBodyType.NO_BODY;
    this.body = "";
    this.requestSettings = new RequestSettings();
  }

  public RequestModel(
      String name,
      HttpMethod method,
      String url,
      Map<String, String> variables,
      Map<String, String> pathParameters,
      LinkedHashMap<String, String> queryParameters,
      Map<String, String> headers,
      RequestBodyType bodyType,
      String body,
      RequestSettings requestSettings) {
    this.name = name;
    this.method = method;
    this.url = url;
    this.variables = variables;
    this.pathParameters = pathParameters;
    this.queryParameters = queryParameters;
    this.headers = headers;
    this.bodyType = bodyType;
    this.body = body;
    this.requestSettings = requestSettings;
  }

  public RequestModel(RequestModel other) {
    this.name = other.name;
    this.method = other.method;
    this.url = other.url;

    this.parentDirectory = other.getParentDirectory();
    this.authorization = other.getAuthorization();

    this.variables = other.variables != null ? new HashMap<>(other.variables) : null;

    this.pathParameters = other.pathParameters != null ? new HashMap<>(other.pathParameters) : null;

    this.queryParameters =
        other.queryParameters != null ? new LinkedHashMap<>(other.queryParameters) : null;

    this.headers = other.headers != null ? new HashMap<>(other.headers) : null;

    this.bodyType = other.bodyType;
    this.body = other.body;

    // Deep copy nested object
    this.requestSettings =
        other.requestSettings != null ? new RequestSettings(other.requestSettings) : null;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public HttpMethod getMethod() {
    return method;
  }

  public void setMethod(HttpMethod method) {
    this.method = method;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public RequestDirectory getParentDirectory() {
    return parentDirectory;
  }

  public void setParentDirectory(RequestDirectory parentDirectory) {
    this.parentDirectory = parentDirectory;
  }

  public Map<String, String> getVariables() {
    return variables;
  }

  public void setVariables(Map<String, String> variables) {
    this.variables = variables;
  }

  public Map<String, String> getPathParameters() {
    return pathParameters;
  }

  public void setPathParameters(Map<String, String> pathParameters) {
    this.pathParameters = pathParameters;
  }

  public LinkedHashMap<String, String> getQueryParameters() {
    return queryParameters;
  }

  public void setQueryParameters(LinkedHashMap<String, String> queryParameters) {
    this.queryParameters = queryParameters;
  }

  public Map<String, String> getHeaders() {
    return headers;
  }

  public void setHeaders(Map<String, String> headers) {
    this.headers = headers;
  }

  public RequestBodyType getBodyType() {
    return bodyType;
  }

  public void setBodyType(RequestBodyType bodyType) {
    this.bodyType = bodyType;
  }

  public String getBody() {
    return body;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public RequestSettings getRequestSettings() {
    return requestSettings;
  }

  public void setRequestSettings(RequestSettings requestSettings) {
    this.requestSettings = requestSettings;
  }

  public Authorization getAuthorization() {
    return authorization;
  }

  public void setAuthorization(Authorization authorization) {
    this.authorization = authorization;
  }
}
