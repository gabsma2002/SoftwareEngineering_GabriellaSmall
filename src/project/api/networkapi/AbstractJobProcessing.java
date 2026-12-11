package project.api.networkapi;

import java.util.List;
import java.util.stream.Collectors;

import project.api.conceptualapi.ComputeRequest;
import project.api.conceptualapi.ComputeResponse;
import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.api.processapi.OutputConfig;
import project.api.processapi.OutputData;

public abstract class AbstractJobProcessing {
    protected final ComputeWorkerAPI computeWorker;
    protected final DataStorageAPI storage;

    protected AbstractJobProcessing(ComputeWorkerAPI computeWorker, DataStorageAPI storage) {
        this.computeWorker = computeWorker;
        this.storage = storage;
    }

    protected boolean isValidJob(SubmitJob job) {
        return job != null && job.getInput() != null && job.getOutput() != null;
    }

    protected InputData readJobInput(InputConfig inputConfig) {
        return storage.readInput(inputConfig);
    }

    protected String computeSingleResult(int num) {
        ComputeRequest req = () -> num;
        ComputeResponse res = computeWorker.computeFactors(req);

        if (res != null && res.getFactors() != null) {
            String factorsJoined = res.getFactors().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(" "));
            return num + ": " + factorsJoined;
        }
        return null;
    }

    protected void writeJobOutput(OutputConfig outputConfig, List<String> results) {
        OutputData outputData = () -> results;
        storage.writeOutput(outputConfig, outputData);
    }
}