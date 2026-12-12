package project.grpc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import project.grpc.network.ComputeEngineServiceGrpc;
import project.grpc.network.JobSubmissionRequest;
import project.grpc.network.JobSubmissionResponse;
import project.grpc.network.NumberList;

public class ComputeEngineClient {

    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = ComputeEngineServer.DEFAULT_PORT;

        ManagedChannel channel = Grpc.newChannelBuilder(host + ":" + port, InsecureChannelCredentials.create())
                .build();
        ComputeEngineServiceGrpc.ComputeEngineServiceBlockingStub stub =
                ComputeEngineServiceGrpc.newBlockingStub(channel);

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Prime Factorization Compute Engine Client ===");
            System.out.print("Choose input mode (1 = Input File, 2 = Typed-in Numbers): ");
            String mode = scanner.nextLine().trim();

            JobSubmissionRequest.Builder requestBuilder = JobSubmissionRequest.newBuilder();

            if ("2".equals(mode)) {
                System.out.print("Enter integers separated by commas or spaces (e.g., 1,15,10,5,2,3,8): ");
                String rawNumbers = scanner.nextLine().trim();
                List<Integer> parsedNumbers = parseNumbers(rawNumbers);
                requestBuilder.setInlineNumbers(
                        NumberList.newBuilder().addAllNumbers(parsedNumbers).build());
            } else {
                System.out.print("Enter input file path (e.g., test/testInputFile.test): ");
                String inputFile = scanner.nextLine().trim();
                requestBuilder.setInputFilePath(inputFile);
            }

            System.out.print("Enter output file path (e.g., clientOutput.txt): ");
            String outputFile = scanner.nextLine().trim();
            requestBuilder.setOutputFilePath(outputFile);

            System.out.print("Enter output delimiter (press Enter for default ','): ");
            String delimiter = scanner.nextLine();
            if (delimiter != null && !delimiter.isEmpty()) {
                requestBuilder.setDelimiter(delimiter);
            }

            JobSubmissionResponse response = stub.submitJob(requestBuilder.build());

            if (response.getSuccess()) {
                System.out.println("SUCCESS: " + response.getMessage());
                Path outPath = Path.of(outputFile);
                if (Files.exists(outPath)) {
                    System.out.println("Output written to " + outputFile + ": " + Files.readString(outPath));
                }
            } else {
                System.out.println("FAILED: " + response.getMessage());
            }
        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static List<Integer> parseNumbers(String rawInput) {
        List<Integer> numbers = new ArrayList<>();
        if (rawInput == null || rawInput.isBlank()) {
            return numbers;
        }
        for (String token : rawInput.split("[,;\\s]+")) {
            if (!token.isBlank()) {
                numbers.add(Integer.parseInt(token.trim()));
            }
        }
        return numbers;
    }
}