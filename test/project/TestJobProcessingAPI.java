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


public class TestJobProcessingAPI {

    @Test
    public void jobProcessingSmokeTest() {
        
        // empty implementation of job processing api
        ComputeWorkerAPI computeWorkerAPI = Mockito.mock(ComputeWorkerAPI.class);
        DataStorageAPI dataStorageAPI = Mockito.mock(DataStorageAPI.class);
        JobProcessingAPI jobProcessingAPI = new JobProcessingImplementation(computeWorkerAPI, dataStorageAPI);

        // mock submitJob parameter
        SubmitJob submitJob = Mockito.mock(SubmitJob.class);

        // call submitjob method and store return value
        JobResponse jobResponse = jobProcessingAPI.submitJob(submitJob);

        // make sure that return value isn't null
        Assertions.assertNotNull(jobResponse);
    }

    
}
