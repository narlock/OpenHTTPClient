package com.narlock.model.request.authorization;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.http.HttpRequest;

public class BearerTokenAuthorization implements Authorization {
  public static final String BEARER_VALUE_PREFIX = "Bearer ";
  private String token;

  @JsonCreator
  public BearerTokenAuthorization(@JsonProperty("token") String token) {
    this.token = token;
  }

  @Override
  public AuthorizationScheme getScheme() {
    return AuthorizationScheme.BEARER_TOKEN;
  }

  @Override
  public void apply(HttpRequest.Builder builder) {
    builder.header(AUTHORIZATION_HEADER, BEARER_VALUE_PREFIX + this.token);
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }
}
