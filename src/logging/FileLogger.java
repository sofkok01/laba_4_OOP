package logging;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileLogger implements ILogger, AutoCloseable {
    private final Path filePath;
    private final BufferedWriter writer;
    private ILogFormatter formatter;

    public FileLogger(String fileName) throws IOException {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Имя файла лога не может быть пустым");
        }
        this.filePath = Path.of(fileName);
        this.writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        this.formatter = new TextFormatter();
    }

    @Override
    public void log(LogEvent event) {
        write(formatter.format(event));
    }

    @Override
    public void write(String formattedLine) {
        try {
            writer.write(formattedLine);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            System.err.println("Ошибка записи в файл лога: " + e.getMessage());
        }
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        if (formatter == null) {
            throw new IllegalArgumentException("Форматтер не может быть null");
        }
        this.formatter = formatter;
    }

    public String getFileName() {
        return filePath.toString();
    }

    @Override
    public void close() {
        try {
            if (writer != null) {
                writer.close();
            }
        } catch (IOException e) {
            System.err.println("Ошибка закрытия файла лога: " + e.getMessage());
        }
    }
}
