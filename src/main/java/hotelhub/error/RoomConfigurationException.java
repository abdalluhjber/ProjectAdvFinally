package hotelhub.error;

public final class RoomConfigurationException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public RoomConfigurationException(String message) {
        super(message);
    }
}
