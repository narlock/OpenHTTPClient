package com.narlock.model.request.authorization;

public enum AuthorizationScheme {
  INHERIT_FROM_GROUP("Inherit from Group"),
  NO_AUTH("No Auth"),
  BEARER_TOKEN("Bearer Token"),
  BASIC_AUTH("Basic Auth"),
  API_KEY("API Key");

  private final String displayName;

  AuthorizationScheme(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  @Override
  public String toString() {
    return displayName;
  }
}
