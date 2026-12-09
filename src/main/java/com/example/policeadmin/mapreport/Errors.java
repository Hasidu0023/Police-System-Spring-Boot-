package com.example.policeadmin.mapreport;

public final class Errors {
    private Errors() {}

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String m) { super(m); }
    }

    /** Firestore unreachable / failed -> 503, which the frontend shim treats as "use direct Firebase". */
    public static class StorageException extends RuntimeException {
        public StorageException(String m, Throwable c) { super(m, c); }
    }
}
