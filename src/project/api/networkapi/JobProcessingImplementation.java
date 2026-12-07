package project.api.networkapi;

import java.util.ArrayList;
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

        if (inputData != null && inputData.getNumbers() != null) {
            List<String> results = new ArrayList<>();

            for (int num : inputData.getNumbers()) {
                ComputeRequest req = () -> num;
                ComputeResponse res = computeWorker.computeFactors(req);

                String factorsJoined = res.getFactors().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", "));
                results.add(num + ": " + factorsJoined);
            }

            OutputData outputData = () -> results;
            storage.writeOutput(outputConfig, outputData);
        }

        return new JobResponse() {};
    }
}