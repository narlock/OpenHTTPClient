package com.narlock.model.request.authorization;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.http.HttpRequest;

public class ApiKeyAuthorization implements Authorization {
  private String key;
  private String value;
  private ApiKeyLocation location;

  @JsonCreator
  public ApiKeyAuthorization(
      @JsonProperty("key") String key,
      @JsonProperty("value") String value,
      @JsonProperty("location") ApiKeyLocation location) {
    this.key = key;
    this.value = value;
    this.location = location;
  }

  @Override
  public AuthorizationScheme getScheme() {
    return AuthorizationScheme.API_KEY;
  }

  @Override
  public void apply(HttpRequest.Builder builder) {
    if (location == ApiKeyLocation.HEADER) {
      builder.header(key, value);
    }
    // TODO Query param logic would need URI rebuilding
  }

  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  public String getValue() {
    return value;
  }

  public void setValue(String value) {
    this.value = value;
  }

  public ApiKeyLocation getLocation() {
    return location;
  }

  public void setLocation(ApiKeyLocation location) {
    this.location = location;
  }
}
