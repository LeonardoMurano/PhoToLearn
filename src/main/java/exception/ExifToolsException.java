package exception;

public class ExifToolsException extends RuntimeException {
    public ExifToolsException(String message) {
        super(message);
    }
    public ExifToolsException(String message, Throwable cause) {
        super(message, cause);
    }
}
