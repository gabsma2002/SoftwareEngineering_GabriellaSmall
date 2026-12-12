package project.grpc;

import java.util.List;

import io.grpc.stub.StreamObserver;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.FileInputConfig;
import project.api.processapi.FileOutputConfig;
import project.api.processapi.InlineInputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.grpc.process.DataStorageServiceGrpc;
import project.grpc.process.ReadInputRequest;
import project.grpc.process.ReadInputResponse;
import project.grpc.process.WriteOutputRequest;
import project.grpc.process.WriteOutputResponse;

public class DataStorageGrpcServiceImpl extends DataStorageServiceGrpc.DataStorageServiceImplBase {

    private final DataStorageAPI storage;

    public DataStorageGrpcServiceImpl(DataStorageAPI storage) {
        this.storage = storage;
    }

    @Override
    public void readInput(ReadInputRequest request, StreamObserver<ReadInputResponse> responseObserver) {
        try {
            InputConfig config;
            if (request.hasInlineNumbers()) {
                config = new InlineInputConfig(request.getInlineNumbers().getNumbersList());
            } else {
                config = new FileInputConfig(request.getFilePath());
            }

            InputData data = storage.readInput(config);
            List<Integer> numbers = (data != null && data.getNumbers() != null) ? data.getNumbers() : List.of();

            ReadInputResponse response = ReadInputResponse.newBuilder()
                    .addAllNumbers(numbers)
                    .setSuccess(!numbers.isEmpty())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onNext(ReadInputResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void writeOutput(WriteOutputRequest request, StreamObserver<WriteOutputResponse> responseObserver) {
        try {
            String delimiter = request.getDelimiter().isEmpty() ? "," : request.getDelimiter();
            FileOutputConfig outputConfig = new FileOutputConfig(request.getFilePath(), delimiter);
            storage.writeOutput(outputConfig, request::getResultsList);

            responseObserver.onNext(WriteOutputResponse.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onNext(WriteOutputResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
        }
    }
}