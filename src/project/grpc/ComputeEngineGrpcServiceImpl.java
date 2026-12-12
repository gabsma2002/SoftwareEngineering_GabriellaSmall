package project.grpc;

import io.grpc.stub.StreamObserver;
import project.api.networkapi.Delimiter;
import project.api.networkapi.JobProcessingAPI;
import project.api.networkapi.JobResponse;
import project.api.networkapi.SubmitJob;
import project.api.processapi.FileInputConfig;
import project.api.processapi.FileOutputConfig;
import project.api.processapi.InlineInputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.OutputConfig;
import project.grpc.network.ComputeEngineServiceGrpc;
import project.grpc.network.JobSubmissionRequest;
import project.grpc.network.JobSubmissionResponse;

public class ComputeEngineGrpcServiceImpl extends ComputeEngineServiceGrpc.ComputeEngineServiceImplBase {

    private final JobProcessingAPI jobProcessing;

    public ComputeEngineGrpcServiceImpl(JobProcessingAPI jobProcessing) {
        this.jobProcessing = jobProcessing;
    }

    @Override
    public void submitJob(JobSubmissionRequest request, StreamObserver<JobSubmissionResponse> responseObserver) {
        try {
            InputConfig inputConfig;
            if (request.hasInlineNumbers()) {
                inputConfig = new InlineInputConfig(request.getInlineNumbers().getNumbersList());
            } else {
                inputConfig = new FileInputConfig(request.getInputFilePath());
            }

            String delimiter = request.getDelimiter().isEmpty() ? "," : request.getDelimiter();
            OutputConfig outputConfig = new FileOutputConfig(request.getOutputFilePath(), delimiter);

            JobResponse result = jobProcessing.submitJob(new SubmitJob() {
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
                    return Delimiter.of(delimiter);
                }
            });

            JobSubmissionResponse grpcResponse = JobSubmissionResponse.newBuilder()
                    .setSuccess(result != null && result.isSuccess())
                    .setMessage(result != null ? result.getMessage() : "Unknown job state")
                    .build();

            responseObserver.onNext(grpcResponse);
            responseObserver.onCompleted();
        } catch (Exception e) {
            JobSubmissionResponse errorResponse = JobSubmissionResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Server error: " + e.getMessage())
                    .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
}