package hotelhub.notification;

import java.util.List;

public interface AuditLog {
    void append(AuditEntry entry);

    List<AuditEntry> entries();
}