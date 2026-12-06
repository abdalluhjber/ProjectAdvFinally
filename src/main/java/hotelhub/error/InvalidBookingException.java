package hotelhub.error;

public final class InvalidBookingException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidBookingException(String message) {
        super(message);
    }
}
