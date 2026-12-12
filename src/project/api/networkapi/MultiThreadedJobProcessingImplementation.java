package project.api.networkapi;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.InputData;

public class MultiThreadedJobProcessingImplementation extends AbstractJobProcessing implements JobProcessingAPI {

    public static final int MAX_THREADS = 4;
    private final ExecutorService executor;

    public MultiThreadedJobProcessingImplementation(ComputeWorkerAPI computeWorker, DataStorageAPI storage) {
        super(computeWorker, storage);
        this.executor = Executors.newFixedThreadPool(MAX_THREADS);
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

            List<Future<String>> futures = new ArrayList<>();
            for (int num : inputData.getNumbers()) {
                futures.add(executor.submit(() -> computeSingleResult(num)));
            }

            List<String> results = new ArrayList<>();
            for (Future<String> future : futures) {
                String formatted = future.get();
                if (formatted != null) {
                    results.add(formatted);
                }
            }

            writeJobOutput(job.getOutput(), results);
            return JobResponse.success("Multi-threaded job completed successfully.");
        } catch (Exception e) {
            return JobResponse.failure("Multi-threaded job failed: " + e.getMessage());
        }
    }

    public void shutdown() {
        executor.shutdown();
    }
}