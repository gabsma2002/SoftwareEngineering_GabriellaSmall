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

    /**
     submits a job for processing, which involves reading input data, computing prime factors, and writing output data.
     validates that the job, input, and output configurations are non-null
     catches all checked and runtime exceptions across the process boundary and returns an empty job response for invalid inputs
     */
    @Override
    public JobResponse submitJob(SubmitJob job) {
        try {
            if (job == null) {
                return new JobResponse() {};
            }

            InputConfig inputConfig = job.getInput();
            OutputConfig outputConfig = job.getOutput();

            if (inputConfig == null || outputConfig == null) {
                return new JobResponse() {};
            }

            InputData inputData = storage.readInput(inputConfig);

            if (inputData != null && inputData.getNumbers() != null && !inputData.getNumbers().isEmpty()) {
                List<String> results = new ArrayList<>();

                for (int num : inputData.getNumbers()) {
                    ComputeRequest req = () -> num;
                    ComputeResponse res = computeWorker.computeFactors(req);

                    if (res != null && res.getFactors() != null) {
                        String factorsJoined = res.getFactors().stream()
                                .map(String::valueOf)
                                .collect(Collectors.joining(" "));
                        results.add(num + ": " + factorsJoined);
                    }
                }

                OutputData outputData = () -> results;
                storage.writeOutput(outputConfig, outputData);
            }

            return new JobResponse() {};
        } catch (Exception e) {
            return new JobResponse() {};
        }
    }
}