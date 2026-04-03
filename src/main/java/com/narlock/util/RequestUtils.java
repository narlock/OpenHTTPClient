package com.narlock.util;

import com.narlock.model.request.RequestDirectory;
import com.narlock.model.request.RequestModel;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Utility class for handling HTTP request
 *
 * @author narlock
 */
public class RequestUtils {

  /**
   * Builds the query string portion for a url given a map of parameters.
   *
   * @param params map of parameters
   * @return query string portion of url (e.g. "?v1=value1&v2=value2"
   */
  public static String buildQueryString(LinkedHashMap<String, String> params) {
    if (params == null || params.isEmpty()) {
      return "";
    }

    StringBuilder query = new StringBuilder("?");

    for (Map.Entry<String, String> entry : params.entrySet()) {
      query.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
    }

    // remove trailing &
    query.setLength(query.length() - 1);

    return query.toString();
  }

  /**
   * Replaces any instance of ":name" with the value of the path parameter with the same name
   *
   * @param url the url of the request
   * @param pathParameters the request's path parameters
   * @return url with injected path parameters
   */
  public static String injectPathParametersInUrl(String url, Map<String, String> pathParameters) {
    String urlWithPathParameters = url;

    for (Map.Entry<String, String> pathParameter : pathParameters.entrySet()) {
      urlWithPathParameters =
          urlWithPathParameters.replace(":" + pathParameter.getKey(), pathParameter.getValue());
    }

    return urlWithPathParameters;
  }

  /**
   * Retrieves all variables for an HTTP request, including from parent directory
   *
   * @param request request to execute
   * @return full map of all variables for the request
   */
  public static Map<String, String> retrieveVariables(RequestModel request) {
    Map<String, String> variables = new HashMap<>();

    // if the request has parent directory, add the variables
    if (request.getParentDirectory() != null) {
      putVariablesInMapRecursive(request.getParentDirectory(), variables);
    }

    // ensure request's variables are put it last so that they are first priority
    variables.putAll(request.getVariables());

    return variables;
  }

  private static void putVariablesInMapRecursive(
      RequestDirectory directory, Map<String, String> variables) {
    // put parent directory first
    if (directory.getParentDirectory() != null) {
      putVariablesInMapRecursive(directory.getParentDirectory(), variables);
    }

    // put child directory override
    variables.putAll(directory.getVariables());
  }

  public static String injectVariablesInUrl(String url, Map<String, String> variables) {
    for (Map.Entry<String, String> variable : variables.entrySet()) {
      url = url.replaceAll(":" + variable.getKey() + "\\b", variable.getValue());
    }
    return url;
  }
}
