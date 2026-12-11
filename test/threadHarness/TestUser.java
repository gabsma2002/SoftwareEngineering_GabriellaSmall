package threadHarness;

import java.io.File;

import project.api.networkapi.Delimiter;
import project.api.networkapi.JobProcessingAPI;
import project.api.networkapi.SubmitJob;
import project.api.processapi.FileInputConfig;
import project.api.processapi.FileOutputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.OutputConfig;

public class TestUser {

    // TODO 3: Updated to your @NetworkAPI interface
    private final JobProcessingAPI coordinator;

    public TestUser(JobProcessingAPI coordinator) {
        this.coordinator = coordinator;
    }

    public void run(String outputPath) {
        char delimiter = ';';
        String inputPath = "test" + File.separatorChar + "testInputFile.test";

        // TODO 4: Submit the compute job using FileInputConfig and FileOutputConfig
        InputConfig inputConfig = new FileInputConfig(inputPath);
        OutputConfig outputConfig = new FileOutputConfig(outputPath);

        coordinator.submitJob(new SubmitJob() {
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
                return new Delimiter() {};
            }
        });
    }
}