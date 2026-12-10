package hotelhub.command;

import hotelhub.error.UndoUnavailableException;
import hotelhub.notification.AuditEntry;
import hotelhub.notification.AuditLog;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public final class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog audit;
    private final Clock clock;
    private final Object changesLock;

    public CommandHistory(AuditLog audit, Clock clock, Object changesLock) {
        this.audit = audit;
        this.clock = clock;
        this.changesLock = changesLock;
    }

    public void execute(Command command) {
        synchronized (changesLock) {
            command.execute();
            undoStack.push(command);
            redoStack.clear();
            record("EXECUTE", command);
        }
    }

    public void undo() {
        synchronized (changesLock) {
            Command command = requireNext(undoStack, "undo");
            command.undo();
            undoStack.pop();
            redoStack.push(command);
            record("UNDO", command);
        }
    }

    public void redo() {
        synchronized (changesLock) {
            Command command = requireNext(redoStack, "redo");
            command.redo();
            redoStack.pop();
            undoStack.push(command);
            record("REDO", command);
        }
    }

    private Command requireNext(Deque<Command> stack, String action) {
        Command next = stack.peek();
        if (next == null) {
            throw new UndoUnavailableException("No action to " + action + ".");
        }
        return next;
    }

    private void record(String operation, Command command) {
        audit.append(new AuditEntry(clock.instant(), "COMMAND_" + operation,
                Optional.of(command.bookingId()), command.label()));
    }
}