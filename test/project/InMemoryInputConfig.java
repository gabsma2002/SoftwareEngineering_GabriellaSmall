package project;
import java.util.List;

import project.api.processapi.InputConfig;


public class InMemoryInputConfig implements InputConfig {
    private final List<Integer> inputs;

    public InMemoryInputConfig(List<Integer> inputs) {
        this.inputs = inputs;
    }

    public List<Integer> getInputs() {
        return inputs;
    }
    
}
