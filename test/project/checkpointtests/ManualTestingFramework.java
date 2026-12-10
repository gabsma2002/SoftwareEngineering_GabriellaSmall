package project.checkpointtests;

import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.conceptualapi.ComputeWorkerImplementation;
import project.api.networkapi.Delimiter;
import project.api.networkapi.JobProcessingAPI;
import project.api.networkapi.JobProcessingImplementation;
import project.api.networkapi.SubmitJob;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.DataStorageImplementation;
import project.api.processapi.FileInputConfig;
import project.api.processapi.FileOutputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.OutputConfig;

public class ManualTestingFramework {

    public static final String INPUT = "manualTestInput.txt";
    public static final String OUTPUT = "manualTestOutput.txt";

    public static void main(String[] args) {
        // TODO 1: Instantiate the components (ConceptualAPI, ProcessAPI, NetworkAPI)
        ComputeWorkerAPI computeWorker = new ComputeWorkerImplementation();
        DataStorageAPI dataStorage = new DataStorageImplementation();
        JobProcessingAPI jobProcessing = new JobProcessingImplementation(computeWorker, dataStorage);

        // TODO 2: Submit a job using INPUT and OUTPUT file configs
        InputConfig inputConfig = new FileInputConfig(INPUT);
        OutputConfig outputConfig = new FileOutputConfig(OUTPUT);

        jobProcessing.submitJob(new SubmitJob() {
            @Override
            public InputConfig getInput() {
                return inputConfig;
            }

            @Override
            public OutputConfig getOutput() {
                return outputConfig;
            }

            @Override
            public Delimiter getDelimiter() {
                return null;
            }
        });
    }
}