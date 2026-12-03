package project;

import java.util.ArrayList;
import java.util.List;

import project.api.processapi.OutputConfig;

public class InMemoryOutputConfig implements OutputConfig {
    private final List<String> outputs = new ArrayList<>();

    public List<String> getOutputs() {
        return outputs;
    }

    public void addOutput(String output) {
        outputs.add(output);
    }
    
}
