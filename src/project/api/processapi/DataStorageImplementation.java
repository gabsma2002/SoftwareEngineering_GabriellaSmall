package project.api.processapi;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataStorageImplementation implements DataStorageAPI {

    @Override
    public InputData readInput(InputConfig input) {
        try {
            if (input instanceof InlineInputConfig inlineConfig) {
                List<Integer> nums = inlineConfig.getNumbers();
                return () -> nums;
            }

            if (!(input instanceof FileInputConfig fileConfig)) {
                return () -> List.of();
            }

            String filePath = fileConfig.getFilePath();
            if (filePath == null || filePath.isBlank()) {
                return () -> List.of();
            }

            List<Integer> parsedNumbers = parseIntegersFromFile(Path.of(filePath));
            return () -> parsedNumbers;
        } catch (Exception e) {
            return () -> List.of();
        }
    }

    @Override
    public void writeOutput(OutputConfig destination, OutputData data) {
        if (!(destination instanceof FileOutputConfig fileOut) || data == null || data.getResults() == null) {
            return;
        }

        String filePath = fileOut.getFilePath();
        if (filePath == null || filePath.isBlank()) {
            return;
        }

        try {
            Path outputPath = Path.of(filePath);
            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }
            String joinedOutput = String.join(fileOut.getDelimiter(), data.getResults());
            Files.writeString(outputPath, joinedOutput);
        } catch (Exception e) {
            // Prevent checked IOException and runtime exceptions from crossing the process boundary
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
        } catch (Exception e) {
            return List.of();
        }
        return numbers;
    }
}