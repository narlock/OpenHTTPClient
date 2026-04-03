package com.narlock.model.request.authorization;

public enum ApiKeyLocation {
  HEADER("Header"),
  QUERY_PARAMETER("Query Parameter");

  private final String displayName;

  ApiKeyLocation(String displayName) {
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
