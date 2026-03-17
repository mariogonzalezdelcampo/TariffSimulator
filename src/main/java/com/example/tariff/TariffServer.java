package com.example.tariff;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.tariff.ConfigManager;

public class TariffServer {
    private static final Logger logger = LoggerFactory.getLogger(TariffServer.class);
    private Server server;

    public void start(int port) throws Exception {
        server = ServerBuilder.forPort(port)
                .addService(new TariffServiceImpl())
                .build()
                .start();
        logger.info("Server started, listening on {}", port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.err.println("*** shutting down gRPC server since JVM is shutting down");
            TariffServer.this.stop();
            System.err.println("*** server shut down");
        }));
    }

    public void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws Exception {
        // Load configuration from YAML
        ConfigManager config = new ConfigManager();
        int port = config.getPort();
        TariffServer server = new TariffServer();
        server.start(port);
        server.blockUntilShutdown();
    }
}
