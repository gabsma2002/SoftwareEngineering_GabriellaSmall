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

    public MultiThreadedJobProcessingImplementation(ComputeWorkerAPI computeWorker, DataStorageAPI storage) {
        super(computeWorker, storage);
    }

    /**
     * Submits a job for multi-threaded processing using a fixed thread pool bounded by MAX_THREADS (4).
     * Dispatches each integer's prime factorization to ConceptualAPI concurrently and collects Futures
     * in input order to preserve deterministic output ordering. Validates that job, input, and output
     * configurations are non-null and catches all exceptions across the network boundary.
     */
    @Override
    public JobResponse submitJob(SubmitJob job) {
        try {
            if (!isValidJob(job)) {
                return new JobResponse() {};
            }

            InputData inputData = readJobInput(job.getInput());

            if (inputData != null && inputData.getNumbers() != null && !inputData.getNumbers().isEmpty()) {
                ExecutorService executor = Executors.newFixedThreadPool(MAX_THREADS);
                try {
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
                } finally {
                    executor.shutdown();
                }
            }

            return new JobResponse() {};
        } catch (Exception e) {
            return new JobResponse() {};
        }
    }
}