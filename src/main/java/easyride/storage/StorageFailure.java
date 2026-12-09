package easyride.storage;

public final class StorageFailure extends RuntimeException {
    public StorageFailure(String message, Throwable cause) { super(message, cause); }
}
