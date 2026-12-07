package project;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.conceptualapi.ComputeWorkerImplementation;
import project.api.networkapi.Delimiter;
import project.api.networkapi.JobProcessingAPI;
import project.api.networkapi.JobProcessingImplementation;
import project.api.networkapi.JobResponse;
import project.api.networkapi.SubmitJob;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputConfig;
import project.api.processapi.OutputConfig;

public class ComputeEngineIntegrationTest {

    @Test
    public void testComputeEngineIntegration() {
        ComputeWorkerAPI computeWorker = new ComputeWorkerImplementation();
        DataStorageAPI dataStorage = new InMemoryDataStorage();
        JobProcessingAPI jobProcessing = new JobProcessingImplementation(computeWorker, dataStorage);

        InMemoryInputConfig inputConfig = new InMemoryInputConfig(List.of(1, 10, 25));
        InMemoryOutputConfig outputConfig = new InMemoryOutputConfig();

        SubmitJob request = new SubmitJob() {
            @Override
            public InputConfig getInput() {
                return inputConfig;
            }

            @Override
            public OutputConfig getOutput() {
                return outputConfig;
            }

            @Override
            public Delimiter getDelimiter() {
                return null;
            }
        };

        JobResponse response = jobProcessing.submitJob(request);
        Assertions.assertNotNull(response);

        List<String> expectedOutputs = List.of(
            "1: ",
            "10: 2, 5",
            "25: 5, 5"
        );
        Assertions.assertEquals(expectedOutputs, outputConfig.getOutputs());
    }
}