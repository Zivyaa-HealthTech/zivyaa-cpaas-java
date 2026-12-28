package in.zivyaa.cpaas;

import java.util.List;

/** The API refused, or could not be reached (status 0). {@code code} is for your program, {@code detail} for a person. */
public final class ZivyaaException extends RuntimeException {
    /** What is wrong in the request, and where (JSON Pointer). */
    public static final class FieldError {
        public final String pointer, detail;
        FieldError(String pointer, String detail) { this.pointer = pointer; this.detail = detail; }
        @Override public String toString() { return pointer + ": " + detail; }
    }

    public final int status;
    public final String code, detail;
    public final transient List<FieldError> errors;
    /** Seconds to wait before asking again when the API said so, else null. */
    public final Integer retryAfter;
    /** Tell us this when you write to us about a request. */
    public final String requestId;

    ZivyaaException(int status, String code, String detail, List<FieldError> errors, Integer retryAfter, String requestId, Throwable cause) {
        super(code + ": " + detail, cause);
        this.status = status; this.code = code; this.detail = detail; this.errors = errors; this.retryAfter = retryAfter; this.requestId = requestId;
    }
}
