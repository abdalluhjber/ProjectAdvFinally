package hotelhub.application;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextReportWriter implements ReportWriter {
    @Override
    public void write(MonthlyReport report, Path path) {
        try {
            Files.writeString(path, report.format() + System.lineSeparator());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot export monthly report to " + path + ".", e);
        }
    }
}