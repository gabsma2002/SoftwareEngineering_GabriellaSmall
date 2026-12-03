package project;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.conceptualapi.ComputeWorkerImplementation;
import project.api.networkapi.JobProcessingAPI;
import project.api.networkapi.JobProcessingImplementation;
import project.api.networkapi.JobResponse;
import project.api.networkapi.SubmitJob;
import project.api.processapi.DataStorageAPI;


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
            public project.api.networkapi.InputData getInput() {
                return null;
            }
            
            @Override 
            public project.api.networkapi.OutputData getOutput() {
                return null;
            }

            @Override
            public project.api.networkapi.Delimiter getDelimiter() {
                return null;
            }

        };
        
        JobResponse response = jobProcessing.submitJob(request);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(outputConfig.getOutputs().isEmpty());

    }

    
}
