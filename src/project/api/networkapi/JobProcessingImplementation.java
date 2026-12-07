package project.api.networkapi;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.api.processapi.OutputConfig;

public class JobProcessingImplementation implements JobProcessingAPI {
    private final ComputeWorkerAPI computeWorker;
    private final DataStorageAPI storage;

    public JobProcessingImplementation(ComputeWorkerAPI computeWorker, DataStorageAPI storage) {
        this.computeWorker = computeWorker;
        this.storage = storage;
    }

    @Override
    public JobResponse submitJob(SubmitJob job) {
        if (job == null) {
            return new JobResponse() {};
        }

        InputConfig inputConfig = job.getInput();
        OutputConfig outputConfig = job.getOutput();

        if (inputConfig == null || outputConfig == null) {
            return new JobResponse() {};
        }

        InputData inputData = storage.readInput(inputConfig);

        return new JobResponse() {};
    }
}