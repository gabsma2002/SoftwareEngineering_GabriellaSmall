package project.api.networkapi;
import project.annotations.NetworkAPIPrototype;

public class JobProccessingPrototype {
    @NetworkAPIPrototype
    public void prototype(JobProcessingAPI job) {
        // Implementation of the prototype method
        JobResponse response = job.submitJob(new SubmitJob() {
            @Override   
            public InputData getInput() {
                return null;
            }

            @Override 
            public OutputData getOutput() {
                return null;
            }

            @Override 
            public Delimiter getDelimiter() {
                return null;
            }

        });



    }

    
}