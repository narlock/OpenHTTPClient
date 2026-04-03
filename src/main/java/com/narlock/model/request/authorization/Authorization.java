package com.narlock.model.request.authorization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.narlock.model.request.RequestDirectory;
import com.narlock.model.request.RequestModel;
import java.net.http.HttpRequest;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
  @JsonSubTypes.Type(value = NoAuthAuthorization.class, name = "NO_AUTH"),
  @JsonSubTypes.Type(value = InheritGroupAuthorization.class, name = "INHERIT_FROM_GROUP"),
  @JsonSubTypes.Type(value = BearerTokenAuthorization.class, name = "BEARER_TOKEN"),
  @JsonSubTypes.Type(value = BasicAuthorization.class, name = "BASIC_AUTH"),
  @JsonSubTypes.Type(value = ApiKeyAuthorization.class, name = "API_KEY")
})
@JsonIgnoreProperties({
  "scheme"
}) // "type" is used in serialization and no "set scheme" method exists
public interface Authorization {
  String AUTHORIZATION_HEADER = "Authorization";

  @JsonIgnore
  AuthorizationScheme getScheme();

  void apply(HttpRequest.Builder builder);

  static Authorization resolve(RequestModel request) {
    Authorization auth = request.getAuthorization();

    if (auth.getScheme() != AuthorizationScheme.INHERIT_FROM_GROUP) {
      return auth;
    }

    RequestDirectory current = request.getParentDirectory();

    while (current != null) {
      Authorization dirAuth = current.getAuthorization();
      if (dirAuth != null && dirAuth.getScheme() != AuthorizationScheme.INHERIT_FROM_GROUP) {
        return dirAuth;
      }
      current = current.getParentDirectory();
    }

    return new NoAuthAuthorization();
  }
}
