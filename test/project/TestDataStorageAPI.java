package project;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import project.api.processapi.DataStorageAPI;
import project.api.processapi.DataStorageImplementation;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;

public class TestDataStorageAPI {

    @Test
    public void dataStorageSmokeTest() {
        // empty implementation of datastorage api
        DataStorageAPI dataStorageAPI = new DataStorageImplementation();

        // mock readinput parameter
        InputConfig inputConfig = Mockito.mock(InputConfig.class);

        // call readinput method and store return value
        InputData inputData = dataStorageAPI.readInput(inputConfig);

        // make sure that return value isn't null
        Assertions.assertNotNull(inputData);
    }


    
}
