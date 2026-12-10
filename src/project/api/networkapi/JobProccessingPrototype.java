package project.api.networkapi;
import project.annotations.NetworkAPIPrototype;
import project.api.processapi.OutputConfig;
import project.api.processapi.InputConfig;

public class JobProccessingPrototype {
    @NetworkAPIPrototype
    public void prototype(JobProcessingAPI job) {
        // Implementation of the prototype method
        JobResponse response = job.submitJob(new SubmitJob() {
            @Override   
            public InputConfig getInput() {
                return null;
            }

            @Override 
            public OutputConfig getOutput() {
                return null;
            }

            @Override 
            public Delimiter getDelimiter() {
                return null;
            }

        });



    }

    
}