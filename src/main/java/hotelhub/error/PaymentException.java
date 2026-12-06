package hotelhub.error;

public final class PaymentException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public PaymentException(String message) {
        super(message);
    }
}
