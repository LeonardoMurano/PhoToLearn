package exception;

public class FotografiaException extends RuntimeException {
    public FotografiaException(String message) {
        super(message);
    }
    public FotografiaException(String message, Throwable cause) {
        super(message, cause);
    }
}
