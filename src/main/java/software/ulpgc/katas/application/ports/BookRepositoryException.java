package software.ulpgc.katas.application.ports;

public final class BookRepositoryException extends RuntimeException {
    public BookRepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
