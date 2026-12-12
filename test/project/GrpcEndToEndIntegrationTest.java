package project;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import project.grpc.ComputeEngineServer;
import project.grpc.DataStorageServer;
import project.grpc.network.ComputeEngineServiceGrpc;
import project.grpc.network.JobSubmissionRequest;
import project.grpc.network.JobSubmissionResponse;
import project.grpc.network.NumberList;

public class GrpcEndToEndIntegrationTest {

    @Test
    public void testEndToEndFileAndInlineInputsOverGrpc(@TempDir Path tempDir) throws Exception {
        int storagePort = 51052;
        int computePort = 51051;

        DataStorageServer storageServer = new DataStorageServer();
        storageServer.start(storagePort);

        ComputeEngineServer computeServer = new ComputeEngineServer();
        computeServer.start(computePort, "localhost", storagePort);

        ManagedChannel channel = Grpc.newChannelBuilder(
                "localhost:" + computePort, InsecureChannelCredentials.create()).build();
        ComputeEngineServiceGrpc.ComputeEngineServiceBlockingStub stub =
                ComputeEngineServiceGrpc.newBlockingStub(channel);

        try {
            // 1. Test file-based input and file-based output with custom delimiter
            Path inputFile = tempDir.resolve("grpcInput.txt");
            Path fileOut = tempDir.resolve("grpcFileOut.txt");
            Files.writeString(inputFile, "1,15,10,5,2,3,8");

            JobSubmissionResponse fileResponse = stub.submitJob(JobSubmissionRequest.newBuilder()
                    .setInputFilePath(inputFile.toString())
                    .setOutputFilePath(fileOut.toString())
                    .setDelimiter(";")
                    .build());

            Assertions.assertTrue(fileResponse.getSuccess());
            Assertions.assertEquals(
                    "1: ;15: 3 5;10: 2 5;5: 5;2: 2;3: 3;8: 2 2 2",
                    Files.readString(fileOut));

            // 2. Test inline (in-memory) input and file-based output
            Path inlineOut = tempDir.resolve("grpcInlineOut.txt");
            JobSubmissionResponse inlineResponse = stub.submitJob(JobSubmissionRequest.newBuilder()
                    .setInlineNumbers(NumberList.newBuilder().addAllNumbers(List.of(84, 12)).build())
                    .setOutputFilePath(inlineOut.toString())
                    .build());

            Assertions.assertTrue(inlineResponse.getSuccess());
            Assertions.assertEquals("84: 2 2 3 7,12: 2 2 3", Files.readString(inlineOut));
        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            computeServer.stop();
            storageServer.stop();
        }
    }
}