package com.narlock.model.request.authorization;

import java.net.http.HttpRequest;

public class InheritGroupAuthorization implements Authorization {

  public InheritGroupAuthorization() {}

  @Override
  public AuthorizationScheme getScheme() {
    return AuthorizationScheme.INHERIT_FROM_GROUP;
  }

  @Override
  public void apply(HttpRequest.Builder builder) {
    throw new IllegalStateException("Inherit authorization must be resolved before applying.");
  }
}
