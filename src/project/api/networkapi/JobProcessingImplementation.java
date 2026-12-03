package project.api.networkapi;
import project.api.conceptualapi.ComputeWorkerAPI;
import project.api.processapi.DataStorageAPI;


public class JobProcessingImplementation implements JobProcessingAPI {
    private final ComputeWorkerAPI computeWorker;
    private final DataStorageAPI storage;

    public JobProcessingImplementation(ComputeWorkerAPI computeWorker, DataStorageAPI storage) {
        this.computeWorker = computeWorker;
        this.storage = storage;
    }

    @Override 
    public JobResponse submitJob(SubmitJob job) {
        return null;
    }


    

    
    
    
    


    
}
