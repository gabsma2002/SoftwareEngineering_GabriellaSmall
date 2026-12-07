package project.api.networkapi;

import project.api.processapi.InputConfig;
import project.api.processapi.OutputConfig;

public interface SubmitJob {
    InputConfig getInput();
    OutputConfig getOutput();
    Delimiter getDelimiter();
}