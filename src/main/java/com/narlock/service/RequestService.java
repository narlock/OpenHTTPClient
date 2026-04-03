package com.narlock.service;

import com.narlock.OpenHTTPClientApplication;
import com.narlock.model.request.RequestBodyType;
import com.narlock.model.request.authorization.*;
import com.narlock.util.Log;
import com.narlock.util.RequestUtils;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Map;
import javax.swing.*;

/**
 * The request service is the class that is responsible for constructing and executing the current
 * request.
 *
 * @author narlock
 */
public class RequestService {
  public static HttpRequest buildRequest() {
    HttpRequest.Builder builder = HttpRequest.newBuilder();

    // set variables in path inside the url
    Map<String, String> variables =
        RequestUtils.retrieveVariables(OpenHTTPClientApplication.selectedRequest);
    String baseUrlWithVariables =
        RequestUtils.injectVariablesInUrl(
            OpenHTTPClientApplication.selectedRequest.getUrl(), variables);

    // set path parameters inside the url
    String urlWithPathParameters =
        RequestUtils.injectPathParametersInUrl(
            baseUrlWithVariables, OpenHTTPClientApplication.selectedRequest.getPathParameters());

    // set url with query parameters
    builder.uri(
        URI.create(
            urlWithPathParameters
                + RequestUtils.buildQueryString(
                    OpenHTTPClientApplication.selectedRequest.getQueryParameters())));

    // set headers
    for (Map.Entry<String, String> header :
        OpenHTTPClientApplication.selectedRequest.getHeaders().entrySet()) {
      if (header.getKey() != null
          && !header.getKey().isBlank()
          && header.getValue() != null
          && !header.getValue().isBlank()) {
        builder.header(header.getKey(), header.getValue());
      }
    }

    // set authorization
    Authorization authorization = Authorization.resolve(OpenHTTPClientApplication.selectedRequest);
    if (authorization instanceof BasicAuthorization basicAuthorization) {
      String credentials =
          basicAuthorization.getUsername() + ":" + basicAuthorization.getPassword();
      String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());
      builder.setHeader(Authorization.AUTHORIZATION_HEADER, "Basic " + encodedCredentials);
    } else if (authorization instanceof BearerTokenAuthorization bearerTokenAuthorization) {
      builder.setHeader(
          Authorization.AUTHORIZATION_HEADER, "Bearer " + bearerTokenAuthorization.getToken());
    } else if (authorization instanceof ApiKeyAuthorization apiKeyAuthorization) {
      if (apiKeyAuthorization.getLocation().equals(ApiKeyLocation.HEADER)) {
        builder.setHeader(apiKeyAuthorization.getKey(), apiKeyAuthorization.getValue());
      }
    }

    // ensure request body header is set accordingly
    String contentType =
        RequestBodyType.getContentType(OpenHTTPClientApplication.selectedRequest.getBodyType());
    if (contentType != null
        && OpenHTTPClientApplication.selectedRequest.getBody() != null
        && !OpenHTTPClientApplication.selectedRequest.getBody().isBlank()) {
      builder.header("Content-Type", contentType);
    }

    // set method and request body
    switch (OpenHTTPClientApplication.selectedRequest.getMethod()) {
      case GET -> builder.GET();
      case POST -> builder.POST(
          HttpRequest.BodyPublishers.ofString(OpenHTTPClientApplication.selectedRequest.getBody()));
      case PUT -> builder.PUT(
          HttpRequest.BodyPublishers.ofString(OpenHTTPClientApplication.selectedRequest.getBody()));
      case DELETE -> builder.DELETE();
      case PATCH -> builder.method(
          "PATCH",
          HttpRequest.BodyPublishers.ofString(OpenHTTPClientApplication.selectedRequest.getBody()));
      case HEAD -> builder.method("HEAD", HttpRequest.BodyPublishers.noBody());
      case OPTIONS -> builder.method("OPTIONS", HttpRequest.BodyPublishers.noBody());
      case TRACE -> builder.method("TRACE", HttpRequest.BodyPublishers.noBody());
      case CONNECT -> builder.method("CONNECT", HttpRequest.BodyPublishers.noBody());
    }

    return builder.build();
  }

  public static void executeRequest() {
    try {
      HttpClient httpClient = HttpClient.newBuilder().followRedirects(getRedirect()).build();

      long start = System.nanoTime();
      HttpResponse<String> response =
          httpClient.send(buildRequest(), HttpResponse.BodyHandlers.ofString());
      long end = System.nanoTime();

      // after receiving response, populate output panel
      Log.debug("RequestService.executeRequest", "Response received: " + response);
      OpenHTTPClientApplication.toggleOutputPanel(true);
      OpenHTTPClientApplication.outputPanel.displayResponse(response, ((end - start) / 1_000_000));
    } catch (Exception e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(
          OpenHTTPClientApplication.frame, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  public static HttpClient.Redirect getRedirect() {
    if (OpenHTTPClientApplication.selectedRequest
        .getRequestSettings()
        .isAutomaticallyFollowRedirects()) {
      return HttpClient.Redirect.NORMAL;
    } else {
      return HttpClient.Redirect.NEVER;
    }
  }
}
