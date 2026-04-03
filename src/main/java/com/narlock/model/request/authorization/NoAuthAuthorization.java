package com.narlock.model.request.authorization;

import java.net.http.HttpRequest;

public class NoAuthAuthorization implements Authorization {

  public NoAuthAuthorization() {}

  @Override
  public AuthorizationScheme getScheme() {
    return AuthorizationScheme.NO_AUTH;
  }

  @Override
  public void apply(HttpRequest.Builder builder) {
    // Does nothing - applies no authorization
  }
}
