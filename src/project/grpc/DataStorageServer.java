package project.grpc;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import project.api.processapi.DataStorageImplementation;

public class DataStorageServer {

    public static final int DEFAULT_PORT = 50052;
    private Server server;

    public void start(int port) throws IOException {
        server = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
                .addService(new DataStorageGrpcServiceImpl(new DataStorageImplementation()))
                .build()
                .start();
        System.out.println("DataStorageServer started on port " + port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                DataStorageServer.this.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
    }

    public void stop() throws InterruptedException {
        if (server != null) {
            server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
        }
    }

    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        DataStorageServer storageServer = new DataStorageServer();
        storageServer.start(port);
        storageServer.blockUntilShutdown();
    }
}