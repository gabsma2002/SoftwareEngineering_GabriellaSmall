package project.api.processapi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataStorageImplementation implements DataStorageAPI {

    @Override
    public InputData readInput(InputConfig input) {
        if (!(input instanceof FileInputConfig)) {
            return () -> List.of();
        }

        String filePath = ((FileInputConfig) input).getFilePath();
        if (filePath == null || filePath.isBlank()) {
            return () -> List.of();
        }

        List<Integer> parsedNumbers = parseIntegersFromFile(Path.of(filePath));
        return () -> parsedNumbers;
    }

    @Override
    public void writeOutput(OutputConfig destination, OutputData data) {
        if (!(destination instanceof FileOutputConfig) || data == null || data.getResults() == null) {
            return;
        }

        String filePath = ((FileOutputConfig) destination).getFilePath();
        if (filePath == null || filePath.isBlank()) {
            return;
        }

        try {
            Path outputPath = Path.of(filePath);
            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }
            String singleLineOutput = String.join(",", data.getResults());
            Files.writeString(outputPath, singleLineOutput);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write output file: " + filePath, e);
        }
    }

    private List<Integer> parseIntegersFromFile(Path path) {
        List<Integer> numbers = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String[] tokens = line.split("[,;\\s]+");
                for (String token : tokens) {
                    if (!token.isBlank()) {
                        numbers.add(Integer.parseInt(token.trim()));
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read input file: " + path, e);
        }
        return numbers;
    }
}