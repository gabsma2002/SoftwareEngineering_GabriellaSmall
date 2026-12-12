package project;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import project.api.conceptualapi.ComputeRequest;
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

public class Checkpoint5ExceptionIntegrationTest {

    @Test
    public void testComputeWorkerExceptionCaughtAtCoordinatorBoundary() {
        ComputeWorkerAPI failingWorker = Mockito.mock(ComputeWorkerAPI.class);
        Mockito.when(failingWorker.computeFactors(Mockito.any(ComputeRequest.class)))
               .thenThrow(new RuntimeException("Simulated unexpected computation error"));

        DataStorageAPI dataStorage = new InMemoryDataStorage();
        JobProcessingAPI jobProcessing = new JobProcessingImplementation(failingWorker, dataStorage);

        InMemoryInputConfig inputConfig = new InMemoryInputConfig(List.of(10, 25));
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

        JobResponse response = Assertions.assertDoesNotThrow(() -> jobProcessing.submitJob(request));
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response.isSuccess());
    }

    @Test
    public void testDataStorageExceptionCaughtAtCoordinatorBoundary() {
        ComputeWorkerAPI computeWorker = new ComputeWorkerImplementation();
        DataStorageAPI failingStorage = Mockito.mock(DataStorageAPI.class);
        Mockito.when(failingStorage.readInput(Mockito.any(InputConfig.class)))
               .thenThrow(new RuntimeException("Simulated unexpected storage failure"));

        JobProcessingAPI jobProcessing = new JobProcessingImplementation(computeWorker, failingStorage);

        InMemoryInputConfig inputConfig = new InMemoryInputConfig(List.of(10));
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

        JobResponse response = Assertions.assertDoesNotThrow(() -> jobProcessing.submitJob(request));
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response.isSuccess());
    }
}