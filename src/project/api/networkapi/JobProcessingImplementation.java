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

    @Override
    public JobResponse submitJob(SubmitJob job) {
        try {
            if (!isValidJob(job)) {
                return JobResponse.failure("Invalid job configuration: job, input, or output is null.");
            }

            InputData inputData = readJobInput(job.getInput());
            if (inputData == null || inputData.getNumbers() == null || inputData.getNumbers().isEmpty()) {
                return JobResponse.failure("No valid integers found in input.");
            }

            List<String> results = new ArrayList<>();
            for (int num : inputData.getNumbers()) {
                String formatted = computeSingleResult(num);
                if (formatted != null) {
                    results.add(formatted);
                }
            }

            writeJobOutput(job.getOutput(), results);
            return JobResponse.success("Job completed successfully.");
        } catch (Exception e) {
            return JobResponse.failure("Job failed: " + e.getMessage());
        }
    }
}