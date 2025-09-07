package servelesspoc.product.exception;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class ProductException extends RuntimeException {
    private final int statusCode;

    public ProductException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
