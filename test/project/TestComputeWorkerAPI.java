package project;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import project.api.conceptualapi.ComputeRequest;
import project.api.conceptualapi.ComputeResponse;
import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.conceptualapi.ComputeWorkerImplementation;

public class TestComputeWorkerAPI {

    @Test
    public void computeworkerSmokeTest() {
        // 1. Explicitly instantiate empty implementation
        ComputeWorkerAPI networkAPI = new ComputeWorkerImplementation();

        // 2. call the method on the implementation and assert the ComputeResponse
        ComputeRequest request = Mockito.mock(ComputeRequest.class);
        ComputeResponse response = networkAPI.computeFactors(request);


        Assertions.assertNotNull(response);
    }
    
}
