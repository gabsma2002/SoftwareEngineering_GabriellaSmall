package project;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import project.api.conceptualapi.ComputeResponse;
import project.api.conceptualapi.ComputeWorkerImplementation;
import project.api.networkapi.Delimiter;
import project.api.networkapi.JobProcessingImplementation;
import project.api.networkapi.JobResponse;
import project.api.networkapi.SubmitJob;
import project.api.processapi.DataStorageImplementation;
import project.api.processapi.FileInputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.api.processapi.OutputConfig;

public class Checkpoint5ValidationTest {

    @Test
    public void testComputeWorkerNullRequestValidation() {
        ComputeWorkerImplementation worker = new ComputeWorkerImplementation();
        ComputeResponse response = Assertions.assertDoesNotThrow(() -> worker.computeFactors(null));
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.getFactors().isEmpty());
    }

    @Test
    public void testDataStorageNullAndBlankInputValidation() {
        DataStorageImplementation storage = new DataStorageImplementation();

        InputData nullResult = Assertions.assertDoesNotThrow(() -> storage.readInput(null));
        Assertions.assertNotNull(nullResult);
        Assertions.assertTrue(nullResult.getNumbers().isEmpty());

        InputData blankPathResult = Assertions.assertDoesNotThrow(() -> storage.readInput(new FileInputConfig("   ")));
        Assertions.assertNotNull(blankPathResult);
        Assertions.assertTrue(blankPathResult.getNumbers().isEmpty());
    }

    @Test
    public void testJobProcessingNullJobAndNullConfigValidation() {
        JobProcessingImplementation coordinator = new JobProcessingImplementation(
                new ComputeWorkerImplementation(),
                new DataStorageImplementation()
        );

        JobResponse nullJobResponse = Assertions.assertDoesNotThrow(() -> coordinator.submitJob(null));
        Assertions.assertNotNull(nullJobResponse);

        SubmitJob jobWithNullConfigs = new SubmitJob() {
            @Override
            public InputConfig getInput() {
                return null;
            }

            @Override
            public OutputConfig getOutput() {
                return null;
            }

            @Override
            public Delimiter getDelimiter() {
                return null;
            }
        };

        JobResponse nullConfigResponse = Assertions.assertDoesNotThrow(() -> coordinator.submitJob(jobWithNullConfigs));
        Assertions.assertNotNull(nullConfigResponse);
    }
}