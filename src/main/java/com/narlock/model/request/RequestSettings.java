package com.narlock.model.request;

/**
 * The request settings model for OpenHTTPClient
 *
 * @author narlock
 */
public class RequestSettings {
  private boolean urlEncoding;
  private boolean automaticallyFollowRedirects;
  private int maxRedirects;
  private long timeout;

  public RequestSettings() {
    this.urlEncoding = false;
    this.automaticallyFollowRedirects = true;
    this.maxRedirects = -1;
    this.timeout = -1;
  }

  public RequestSettings(
      boolean urlEncoding, boolean automaticallyFollowRedirects, int maxRedirects, long timeout) {
    this.urlEncoding = urlEncoding;
    this.automaticallyFollowRedirects = automaticallyFollowRedirects;
    this.maxRedirects = maxRedirects;
    this.timeout = timeout;
  }

  public RequestSettings(RequestSettings other) {
    this.urlEncoding = other.urlEncoding;
    this.automaticallyFollowRedirects = other.automaticallyFollowRedirects;
    this.maxRedirects = other.maxRedirects;
    this.timeout = other.timeout;
  }

  public boolean isUrlEncoding() {
    return urlEncoding;
  }

  public void setUrlEncoding(boolean urlEncoding) {
    this.urlEncoding = urlEncoding;
  }

  public boolean isAutomaticallyFollowRedirects() {
    return automaticallyFollowRedirects;
  }

  public void setAutomaticallyFollowRedirects(boolean automaticallyFollowRedirects) {
    this.automaticallyFollowRedirects = automaticallyFollowRedirects;
  }

  public int getMaxRedirects() {
    return maxRedirects;
  }

  public void setMaxRedirects(int maxRedirects) {
    this.maxRedirects = maxRedirects;
  }

  public long getTimeout() {
    return timeout;
  }

  public void setTimeout(long timeout) {
    this.timeout = timeout;
  }
}
