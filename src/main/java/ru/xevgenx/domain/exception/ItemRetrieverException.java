package ru.xevgenx.domain.exception;

public class ItemRetrieverException extends RuntimeException {
    public ItemRetrieverException(String message) {
        super(message);
    }

    public ItemRetrieverException(Throwable cause) {
        super(cause);
    }
}
