package project.api.networkapi;

import project.annotations.NetworkAPI;

@NetworkAPI 
public interface JobProcessingAPI {
    JobResponse submitJob(SubmitJob job);

}