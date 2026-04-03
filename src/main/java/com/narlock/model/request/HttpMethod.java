package com.narlock.model.request;

import java.awt.*;

public enum HttpMethod {
  GET("GET", new Color(0, 112, 0)),
  POST("POST", new Color(0, 64, 200)),
  PUT("PUT", new Color(230, 100, 0)),
  DELETE("DELETE", new Color(220, 20, 60)),
  PATCH("PATCH", new Color(128, 43, 226)),
  HEAD("HEAD", new Color(0, 206, 209)),
  OPTIONS("OPTIONS", new Color(128, 128, 128)),
  TRACE("TRACE", new Color(255, 105, 180)),
  CONNECT("CONNECT", new Color(139, 69, 19));

  private final String name;
  private final Color color;

  HttpMethod(String name, Color color) {
    this.name = name;
    this.color = color;
  }

  public String getName() {
    return name;
  }

  public Color getColor() {
    return color;
  }
}
