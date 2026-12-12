package project.grpc;

import java.util.List;
import java.util.concurrent.TimeUnit;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import project.api.processapi.DataStorageAPI;
import project.api.processapi.FileInputConfig;
import project.api.processapi.FileOutputConfig;
import project.api.processapi.InlineInputConfig;
import project.api.processapi.InputConfig;
import project.api.processapi.InputData;
import project.api.processapi.OutputConfig;
import project.api.processapi.OutputData;
import project.grpc.process.DataStorageServiceGrpc;
import project.grpc.process.InlineNumbers;
import project.grpc.process.ReadInputRequest;
import project.grpc.process.ReadInputResponse;
import project.grpc.process.WriteOutputRequest;

public class GrpcDataStorageClient implements DataStorageAPI {

    private final ManagedChannel channel;
    private final DataStorageServiceGrpc.DataStorageServiceBlockingStub blockingStub;

    public GrpcDataStorageClient(String host, int port) {
        this(Grpc.newChannelBuilder(host + ":" + port, InsecureChannelCredentials.create()).build());
    }

    public GrpcDataStorageClient(ManagedChannel channel) {
        this.channel = channel;
        this.blockingStub = DataStorageServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public InputData readInput(InputConfig input) {
        try {
            ReadInputRequest.Builder reqBuilder = ReadInputRequest.newBuilder();
            if (input instanceof InlineInputConfig inlineConfig) {
                reqBuilder.setInlineNumbers(
                        InlineNumbers.newBuilder().addAllNumbers(inlineConfig.getNumbers()).build());
            } else if (input instanceof FileInputConfig fileConfig && fileConfig.getFilePath() != null) {
                reqBuilder.setFilePath(fileConfig.getFilePath());
            } else {
                return () -> List.of();
            }

            ReadInputResponse response = blockingStub.readInput(reqBuilder.build());
            List<Integer> numbers = response.getNumbersList();
            return () -> numbers;
        } catch (Exception e) {
            return () -> List.of();
        }
    }

    @Override
    public void writeOutput(OutputConfig destination, OutputData data) {
        if (!(destination instanceof FileOutputConfig fileOut) || data == null || data.getResults() == null) {
            return;
        }
        String filePath = fileOut.getFilePath();
        if (filePath == null || filePath.isBlank()) {
            return;
        }

        try {
            WriteOutputRequest request = WriteOutputRequest.newBuilder()
                    .setFilePath(filePath)
                    .addAllResults(data.getResults())
                    .setDelimiter(fileOut.getDelimiter())
                    .build();
            blockingStub.writeOutput(request);
        } catch (Exception e) {
            // Catch RPC exceptions across the process boundary
        }
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }
}