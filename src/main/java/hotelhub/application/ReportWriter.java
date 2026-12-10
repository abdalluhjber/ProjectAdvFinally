package hotelhub.application;

import java.nio.file.Path;

public interface ReportWriter {
    void write(MonthlyReport report, Path path);
}