package project.api.processapi;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataStorageImplementation implements DataStorageAPI {

    /* reads integers from the input source
    validates that input is non-null with a non-blank file path
    catches all checked and runtime exceptions across the process boundary and returns
    an empty inputdata for invalid inputs */
   @Override
    public InputData readInput(InputConfig input) {
        try {
            if (!(input instanceof FileInputConfig)) {
                return () -> List.of();
            }

            String filePath = ((FileInputConfig) input).getFilePath();
            if (filePath == null || filePath.isBlank()) {
                return () -> List.of();
            }

            List<Integer> parsedNumbers = parseIntegersFromFile(Path.of(filePath));
            return () -> parsedNumbers;
        } catch (Exception e) {
            return () -> List.of();
        }
    }


    /* writes the output data to the specified destination
    validates that the destination is a FileOutputConfig and that the data is non-null with non-null results
    catches all checked and runtime exceptions across the process boundary and returns without writing for invalid inputs
    */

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
        } catch (Exception e) {
            // prevent checked ioexception and runtime exceptions from crossing the process boundary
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