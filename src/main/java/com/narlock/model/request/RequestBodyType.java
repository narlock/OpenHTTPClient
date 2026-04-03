package com.narlock.model.request;

public enum RequestBodyType {
  NO_BODY("No Body"),
  MULTIPART_FORM("Multipart Form"),
  FORM_URL_ENCODED("Form URL Encoded"),
  RAW_JSON("Raw JSON"),
  RAW_XML("Raw XML"),
  RAW_TEXT("Raw Text"),
  RAW_HTML("Raw HTML"),
  RAW_JAVASCRIPT("Raw JavaScript");

  private final String displayName;

  RequestBodyType(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  @Override
  public String toString() {
    return displayName;
  }

  public static String getContentType(RequestBodyType bodyType) {
    return switch (bodyType) {
      case MULTIPART_FORM -> "multipart/form-data";
      case FORM_URL_ENCODED -> "application/x-www-form-urlencoded";
      case RAW_JSON -> "application/json";
      case RAW_XML -> "application/xml";
      case RAW_TEXT -> "text/plain";
      case RAW_HTML -> "text/html";
      case RAW_JAVASCRIPT -> "application/javascript";
      case NO_BODY -> null; // no content type needed
    };
  }
}
