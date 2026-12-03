package project;

import java.util.List;

import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.api.processapi.OutputConfig;
import project.api.processapi.OutputData;

public class InMemoryDataStorage implements DataStorageAPI {
    
    @Override 
    public InputData readInput(InputConfig input) {
        InMemoryInputConfig inMemoryInput = (InMemoryInputConfig) input;
        List<Integer> numbers = inMemoryInput.getInputs();

        return new InputData() {
            @Override 
            public List<Integer> getNumbers() {
                return numbers;
            }
        };
    }

    @Override
    public void writeOutput(OutputConfig destination, OutputData data) {
        InMemoryOutputConfig inMemoryOutput = (InMemoryOutputConfig) destination;

        inMemoryOutput.addOutput(data.toString());
    }

    
}
