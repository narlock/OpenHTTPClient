package com.narlock.model.request.authorization;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.http.HttpRequest;
import java.util.Base64;

public class BasicAuthorization implements Authorization {
  public static final String BASIC_VALUE_PREFIX = "Basic ";
  private String username;
  private String password;

  @JsonCreator
  public BasicAuthorization(
      @JsonProperty("username") String username, @JsonProperty("password") String password) {
    this.username = username;
    this.password = password;
  }

  @Override
  public AuthorizationScheme getScheme() {
    return AuthorizationScheme.BASIC_AUTH;
  }

  @Override
  public void apply(HttpRequest.Builder builder) {
    String value = username + ":" + password;
    String encoded = Base64.getEncoder().encodeToString(value.getBytes());
    builder.header(AUTHORIZATION_HEADER, BASIC_VALUE_PREFIX + encoded);
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
