package project;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.networkapi.JobProcessingAPI;
import project.api.networkapi.JobProcessingImplementation;
import project.api.networkapi.JobResponse;
import project.api.networkapi.SubmitJob;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputConfig;
import project.api.processapi.OutputConfig;

public class TestJobProcessingAPI {

    @Test
    public void jobProcessingSmokeTest() {
        ComputeWorkerAPI computeWorkerAPI = Mockito.mock(ComputeWorkerAPI.class);
        DataStorageAPI dataStorageAPI = Mockito.mock(DataStorageAPI.class);
        JobProcessingAPI jobProcessingAPI = new JobProcessingImplementation(computeWorkerAPI, dataStorageAPI);

        InputConfig inputConfig = Mockito.mock(InputConfig.class);
        OutputConfig outputConfig = Mockito.mock(OutputConfig.class);
        SubmitJob submitJob = Mockito.mock(SubmitJob.class);
        Mockito.when(submitJob.getInput()).thenReturn(inputConfig);
        Mockito.when(submitJob.getOutput()).thenReturn(outputConfig);

        JobResponse jobResponse = jobProcessingAPI.submitJob(submitJob);
        Assertions.assertNotNull(jobResponse);
    }
}