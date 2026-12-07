package project.api.processapi;

public class FileOutputConfig implements OutputConfig {
    private final String filePath;

    public FileOutputConfig(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}