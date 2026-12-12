package project.grpc;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import project.api.conceptualapi.ComputeWorkerImplementation;
import project.api.networkapi.MultiThreadedJobProcessingImplementation;

public class ComputeEngineServer {

    public static final int DEFAULT_PORT = 50051;
    private Server server;
    private MultiThreadedJobProcessingImplementation coordinator;
    private GrpcDataStorageClient storageClient;

    public void start(int port, String storageHost, int storagePort) throws IOException {
        storageClient = new GrpcDataStorageClient(storageHost, storagePort);
        coordinator = new MultiThreadedJobProcessingImplementation(
                new ComputeWorkerImplementation(),
                storageClient
        );

        server = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
                .addService(new ComputeEngineGrpcServiceImpl(coordinator))
                .build()
                .start();

        System.out.println("ComputeEngineServer started on port " + port
                + " connected to DataStorageServer at " + storageHost + ":" + storagePort);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                ComputeEngineServer.this.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
    }

    public void stop() throws InterruptedException {
        if (server != null) {
            server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
        }
        if (coordinator != null) {
            coordinator.shutdown();
        }
        if (storageClient != null) {
            storageClient.shutdown();
        }
    }

    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        String storageHost = args.length > 1 ? args[1] : "localhost";
        int storagePort = args.length > 2 ? Integer.parseInt(args[2]) : DataStorageServer.DEFAULT_PORT;

        ComputeEngineServer computeServer = new ComputeEngineServer();
        computeServer.start(port, storageHost, storagePort);
        computeServer.blockUntilShutdown();
    }
}