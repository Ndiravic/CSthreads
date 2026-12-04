package server;

import interfaces.GradeService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class PerformanceBenchmark {

    private static final int REQUESTS_PER_WORKER = 1000;

    public static void main(String[] args) throws Exception {

        // Connect to the running RMI server
        Registry registry =
                LocateRegistry.getRegistry("localhost", 1099);

        GradeService remote =
                (GradeService) registry.lookup("KYUCampusGrade");

        // Create a local service instance
        GradeServiceImpl localImpl = new GradeServiceImpl(20);
        GradeService local = localImpl;

        // Prepare identical test records
        local.submitMark("PERF001", "SPC2401", 78);
        remote.submitMark("PERF001", "SPC2401", 78);

        int[] workerCounts = {1, 2, 4, 8, 16};

        System.out.println("\n===== PERFORMANCE RESULTS =====");
        System.out.println("Requests per worker: " + REQUESTS_PER_WORKER);

        System.out.println("\nLOCAL CALLS");
        System.out.println("Workers | Mean Latency (ms) | Throughput (req/s)");

        for (int workers : workerCounts) {
            runBenchmark(local, workers);
        }

        System.out.println("\nREMOTE RMI CALLS");
        System.out.println("Workers | Mean Latency (ms) | Throughput (req/s)");

        for (int workers : workerCounts) {
            runBenchmark(remote, workers);
        }

        UnicastRemoteObject.unexportObject(localImpl, true);
    }

    private static void runBenchmark(
            GradeService service, int workers) throws Exception {

        ExecutorService pool =
                Executors.newFixedThreadPool(workers);

        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);

        AtomicLong totalLatency = new AtomicLong(0);

        Future<?>[] futures = new Future<?>[workers];

        for (int i = 0; i < workers; i++) {

            futures[i] = pool.submit(() -> {

                ready.countDown();

                try {
                    start.await();

                    for (int j = 0; j < REQUESTS_PER_WORKER; j++) {

                        long begin = System.nanoTime();

                        service.getMark("PERF001", "SPC2401");

                        long end = System.nanoTime();

                        totalLatency.addAndGet(end - begin);
                    }

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }

        // Wait until all workers are ready
        ready.await();

        long overallStart = System.nanoTime();
        start.countDown();

        // Wait for all requests to finish
        for (Future<?> future : futures) {
            future.get();
        }

        long overallEnd = System.nanoTime();

        long totalRequests =
                (long) workers * REQUESTS_PER_WORKER;

        double meanLatency =
                totalLatency.get() / (double) totalRequests / 1_000_000.0;

        double elapsedSeconds =
                (overallEnd - overallStart) / 1_000_000_000.0;

        double throughput =
                totalRequests / elapsedSeconds;

        System.out.printf(
                "%7d | %17.4f | %18.2f%n",
                workers, meanLatency, throughput
        );

        pool.shutdown();
    }
}
