
package server;

import interfaces.GradeService;
import interfaces.StudentListener;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GradeServiceImpl extends UnicastRemoteObject
        implements GradeService {

    private final ConcurrentHashMap<String, Integer> marks;
    private final ConcurrentHashMap<String, String> requests;
    private final ConcurrentHashMap<String, Subscriber> subscribers;

    private final ExecutorService notificationPool;
    private final ScheduledExecutorService leaseScheduler;

    private static final long DEFAULT_LEASE = 60000;
    private static final long CLEANUP_INTERVAL_SECONDS = 5;

    private static class Subscriber {

        StudentListener listener;
        long expiryTime;

        Subscriber(StudentListener listener, long expiryTime) {
            this.listener = listener;
            this.expiryTime = expiryTime;
        }
    }

    // constructor for testing
    public GradeServiceImpl() throws RemoteException {
        this(20);
    }
    // Constructor with configurable notification thread count
    public GradeServiceImpl(int notificationThreads)
            throws RemoteException {

        super();

        if (notificationThreads <= 0) {
            throw new IllegalArgumentException(
                "Notification thread count must be greater than zero."
            );
        }

        marks = new ConcurrentHashMap<>();
        requests = new ConcurrentHashMap<>();
        subscribers = new ConcurrentHashMap<>();

        notificationPool =
                Executors.newFixedThreadPool(notificationThreads);

        leaseScheduler =
                Executors.newSingleThreadScheduledExecutor();

        leaseScheduler.scheduleAtFixedRate(
            this::removeExpiredSubscribers,
            CLEANUP_INTERVAL_SECONDS,
            CLEANUP_INTERVAL_SECONDS,
            TimeUnit.SECONDS
        );

        System.out.println(
            "Automatic lease expiry scheduler started."
        );

        System.out.println(
            "Notification thread pool size: " + notificationThreads
        );
    }

    @Override
    public void submitMark(String studentId, String unitCode, int mark)
            throws RemoteException {

        submitMark(
            java.util.UUID.randomUUID().toString(),
            studentId,
            unitCode,
            mark
        );
    }

    @Override
    public void submitMark(String requestId, String studentId,
                           String unitCode, int mark)
            throws RemoteException {

        if (requestId == null || requestId.trim().isEmpty()
                || studentId == null || studentId.trim().isEmpty()
                || unitCode == null || unitCode.trim().isEmpty()
                || mark < 0 || mark > 100) {

            throw new RemoteException("Invalid mark submission.");
        }

        String key = studentId + ":" + unitCode;
        String requestData = key + ":" + mark;

        String previousRequest =
                requests.putIfAbsent(requestId, requestData);

        if (previousRequest != null) {

            if (!previousRequest.equals(requestData)) {
                throw new RemoteException(
                    "Request ID already used for different data."
                );
            }

            System.out.println(
                "Duplicate request ignored: " + requestId
            );

            return;
        }

        marks.put(key, mark);

        System.out.println(
            "Mark submitted for " + studentId
        );
    }

    @Override
    public int getMark(String studentId, String unitCode)
            throws RemoteException {

        String key = studentId + ":" + unitCode;

        return marks.getOrDefault(key, -1);
    }

    @Override
    public void publishMarks(String unitCode)
            throws RemoteException {

        System.out.println(
            "Publishing marks for " + unitCode
        );

        long now = System.currentTimeMillis();

        for (Map.Entry<String, Subscriber> entry
                : subscribers.entrySet()) {

            String studentId = entry.getKey();
            Subscriber subscriber = entry.getValue();

            if (subscriber.expiryTime <= now) {

                if (subscribers.remove(studentId, subscriber)) {
                    System.out.println(
                        "Expired subscription: " + studentId
                    );
                }

                continue;
            }

            notificationPool.submit(() -> {

                try {

                    subscriber.listener.markPublished(unitCode);

                    System.out.println(
                        "Notification sent to " + studentId
                    );

                } catch (RemoteException e) {

                    subscribers.remove(studentId, subscriber);

                    FailureLogger.log(
                        "Could not notify student "
                        + studentId + ": " + e.getMessage()
                    );

                    System.out.println(
                        "Removed unreachable student: " + studentId
                    );
                }
            });
        }
    }

    @Override
    public void subscribe(String studentId, StudentListener listener)
            throws RemoteException {

        subscribe(studentId, listener, DEFAULT_LEASE);
    }

    @Override
    public void subscribe(String studentId, StudentListener listener,
                          long leaseMillis)
            throws RemoteException {

        if (studentId == null || studentId.trim().isEmpty()
                || listener == null || leaseMillis <= 0) {

            throw new RemoteException(
                "Invalid subscription details."
            );
        }

        long expiryTime = System.currentTimeMillis() + leaseMillis;

        subscribers.put(
            studentId,
            new Subscriber(listener, expiryTime)
        );

        System.out.println(
            studentId + " subscribed successfully."
        );
    }

    @Override
    public void unsubscribe(String studentId)
            throws RemoteException {

        subscribers.remove(studentId);

        System.out.println(
            studentId + " unsubscribed."
        );
    }

    // Automatically remove expired subscriptions
    private void removeExpiredSubscribers() {

        long now = System.currentTimeMillis();

        for (Map.Entry<String, Subscriber> entry
                : subscribers.entrySet()) {

            String studentId = entry.getKey();
            Subscriber subscriber = entry.getValue();

            if (subscriber.expiryTime <= now) {

                if (subscribers.remove(studentId, subscriber)) {

                    System.out.println(
                        "Automatically removed expired subscription: "
                        + studentId
                    );
                }
            }
        }
    }

    // Shut down background services
    public void shutdown() {

        System.out.println(
            "Stopping notification and lease expiry services..."
        );

        leaseScheduler.shutdownNow();
        notificationPool.shutdownNow();

        System.out.println(
            "Background services stopped."
        );
    }
}
