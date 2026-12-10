package hotelhub.command;

public interface Command {
    String label();

    long bookingId();

    void execute();

    void undo();

    void redo();
}