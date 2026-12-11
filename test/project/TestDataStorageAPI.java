package project;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import project.api.processapi.DataStorageAPI;
import project.api.processapi.DataStorageImplementation;
import project.api.processapi.FileInputConfig;
import project.api.processapi.FileOutputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.api.processapi.OutputData;

public class TestDataStorageAPI {

    @Test
    public void dataStorageSmokeTest() {
        DataStorageAPI dataStorageAPI = new DataStorageImplementation();

        // mock readinput parameter
        InputConfig inputConfig = Mockito.mock(InputConfig.class);

        // call readinput method and store return value
        InputData inputData = dataStorageAPI.readInput(inputConfig);

        // make sure that return value isn't null
        Assertions.assertNotNull(inputData);
    }

    @Test
    public void testReadAndWriteWithFileConfigs(@TempDir Path tempDir) throws Exception {
        DataStorageAPI dataStorageAPI = new DataStorageImplementation();

        // 1. Create a real temporary input file with comma-separated integers
        Path inputFile = tempDir.resolve("testInput.txt");
        Files.writeString(inputFile, "10,25,42");

        FileInputConfig fileInputConfig = new FileInputConfig(inputFile.toString());
        InputData inputData = dataStorageAPI.readInput(fileInputConfig);

        Assertions.assertNotNull(inputData);
        Assertions.assertEquals(List.of(10, 25, 42), inputData.getNumbers());

        // 2. Write results to a real temporary output file
        Path outputFile = tempDir.resolve("testOutput.txt");
        FileOutputConfig fileOutputConfig = new FileOutputConfig(outputFile.toString());
        OutputData outputData = () -> List.of("10: 2 5", "25: 5 5", "42: 2 3 7");

        dataStorageAPI.writeOutput(fileOutputConfig, outputData);

        Assertions.assertTrue(Files.exists(outputFile));
        String writtenContent = Files.readString(outputFile);
        Assertions.assertEquals("10: 2 5,25: 5 5,42: 2 3 7", writtenContent);
    }
}