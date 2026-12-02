package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class Server {

    // Default configuration
    private static final int DEFAULT_PORT = 1099;
    private static final int DEFAULT_NOTIFICATION_THREADS = 20;

    public static void main(String[] args) {

        Registry registry = null;
        GradeServiceImpl service = null;

        try {

            // Read configuration
            int port = DEFAULT_PORT;
            int notificationThreads = DEFAULT_NOTIFICATION_THREADS;

            if (args.length >= 1) {
                port = Integer.parseInt(args[0]);
            }

            if (args.length >= 2) {
                notificationThreads = Integer.parseInt(args[1]);
            }

            // Validate configuration
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException(
                    "Port must be between 1 and 65535."
                );
            }

            if (notificationThreads <= 0) {
                throw new IllegalArgumentException(
                    "Notification threads must be greater than zero."
                );
            }

            // Start RMI registry
            registry = LocateRegistry.createRegistry(port);

            // Start grade service with configurable thread pool
            service = new GradeServiceImpl(notificationThreads);

            registry.rebind("KYUCampusGrade", service);

            System.out.println(
                "KYUCampusGrade Server is running..."
            );

            System.out.println(
                "Registry port: " + port
            );

            System.out.println(
                "Notification threads: " + notificationThreads
            );

            System.out.println(
                "Waiting for clients..."
            );

            // References for shutdown hook
            final Registry finalRegistry = registry;
            final GradeServiceImpl finalService = service;

            // Graceful shutdown
            Runtime.getRuntime().addShutdownHook(
                new Thread(() -> {

                    System.out.println(
                        "\nShutting down KYUCampusGrade Server..."
                    );

                    try {

                        finalRegistry.unbind("KYUCampusGrade");

                        System.out.println(
                            "Service unbound successfully."
                        );

                    } catch (Exception e) {

                        System.out.println(
                            "Could not unbind service: "
                            + e.getMessage()
                        );
                    }

                    finalService.shutdown();

                    try {

                        UnicastRemoteObject.unexportObject(
                            finalService, true
                        );

                        UnicastRemoteObject.unexportObject(
                            finalRegistry, true
                        );

                        System.out.println(
                            "RMI resources released successfully."
                        );

                    } catch (Exception e) {

                        System.out.println(
                            "Error releasing RMI resources: "
                            + e.getMessage()
                        );
                    }

                    System.out.println(
                        "Server shutdown complete."
                    );

                }, "Server-Shutdown-Hook")
            );

        } catch (Exception e) {

            FailureLogger.log(
                "Server startup failure: " + e.getMessage()
            );

            e.printStackTrace();

            // Clean up if startup fails
            if (service != null) {
                service.shutdown();

                try {
                    UnicastRemoteObject.unexportObject(
                        service, true
                    );
                } catch (Exception ignored) {
                }
            }

            if (registry != null) {
                try {
                    UnicastRemoteObject.unexportObject(
                        registry, true
                    );
                } catch (Exception ignored) {
                }
            }
        }
    }
}