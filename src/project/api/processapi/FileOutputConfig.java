package project.api.processapi;

public class FileOutputConfig implements OutputConfig {
    private final String filePath;
    private final String delimiter;

    public FileOutputConfig(String filePath) {
        this(filePath, ",");
    }

    public FileOutputConfig(String filePath, String delimiter) {
        this.filePath = filePath;
        this.delimiter = (delimiter == null || delimiter.isEmpty()) ? "," : delimiter;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getDelimiter() {
        return delimiter;
    }
}