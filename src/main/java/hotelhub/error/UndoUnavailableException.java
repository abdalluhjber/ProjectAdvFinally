package hotelhub.error;

public final class UndoUnavailableException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public UndoUnavailableException(String message) {
        super(message);
    }
}
