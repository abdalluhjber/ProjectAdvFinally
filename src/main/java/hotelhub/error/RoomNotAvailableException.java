package hotelhub.error;

public final class RoomNotAvailableException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public RoomNotAvailableException(String message) {
        super(message);
    }
}
