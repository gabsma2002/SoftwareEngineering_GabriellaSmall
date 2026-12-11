package project.api.networkapi;

import java.util.ArrayList;
import java.util.List;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputData;

public class JobProcessingImplementation extends AbstractJobProcessing implements JobProcessingAPI {

    public JobProcessingImplementation(ComputeWorkerAPI computeWorker, DataStorageAPI storage) {
        super(computeWorker, storage);
    }

    /**
     * Submits a job for single-threaded processing, reading input data, computing prime factors,
     * and writing output data. Validates that job, input, and output configurations are non-null
     * and catches all exceptions across the network boundary.
     */
    @Override
    public JobResponse submitJob(SubmitJob job) {
        try {
            if (!isValidJob(job)) {
                return new JobResponse() {};
            }

            InputData inputData = readJobInput(job.getInput());

            if (inputData != null && inputData.getNumbers() != null && !inputData.getNumbers().isEmpty()) {
                List<String> results = new ArrayList<>();

                for (int num : inputData.getNumbers()) {
                    String formatted = computeSingleResult(num);
                    if (formatted != null) {
                        results.add(formatted);
                    }
                }

                writeJobOutput(job.getOutput(), results);
            }

            return new JobResponse() {};
        } catch (Exception e) {
            return new JobResponse() {};
        }
    }
}