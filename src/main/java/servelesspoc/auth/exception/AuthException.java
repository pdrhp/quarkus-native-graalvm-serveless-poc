package servelesspoc.auth.exception;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class AuthException extends RuntimeException {
  private final int statusCode;

  public AuthException(String message, int statusCode) {
    super(message);
    this.statusCode = statusCode;
  }

  public int getStatusCode() {
    return statusCode;
  }
}
