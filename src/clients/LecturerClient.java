package clients;

import interfaces.GradeService;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.UUID;

public class LecturerClient {

    private static final int RESPONSE_TIMEOUT_MS = 5000;
    private static final int MAX_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 1000;

    static {
        System.setProperty(
            "sun.rmi.transport.tcp.responseTimeout",
            String.valueOf(RESPONSE_TIMEOUT_MS)
        );

        System.setProperty(
            "sun.rmi.transport.tcp.handshakeTimeout",
            String.valueOf(RESPONSE_TIMEOUT_MS)
        );
    }

    public static void main(String[] args) {

        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1
                ? Integer.parseInt(args[1]) : 1099;

        try {
            Registry registry =
                    LocateRegistry.getRegistry(host, port);

            GradeService service =
                    (GradeService) registry.lookup(
                        "KYUCampusGrade"
                    );

            Scanner input = new Scanner(System.in);

            System.out.println(
                "Lecturer connected successfully!"
            );

            System.out.print("Enter Student ID: ");
            String studentId = input.nextLine();

            System.out.print("Enter Unit Code: ");
            String unitCode = input.nextLine();

            System.out.print("Enter Student Mark: ");
            int mark = Integer.parseInt(input.nextLine());

            // Generate ONCE. Never generate a new ID during retries.
            String requestId = UUID.randomUUID().toString();

            submitMarkWithRetry(
                service,
                requestId,
                studentId,
                unitCode,
                mark
            );

            System.out.println(
                "Mark submitted successfully!"
            );

            service.publishMarks(unitCode);

            System.out.println(
                "Marks published successfully!"
            );

            input.close();

        } catch (Exception e) {

            System.out.println(
                "Lecturer client error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private static void submitMarkWithRetry(
            GradeService service,
            String requestId,
            String studentId,
            String unitCode,
            int mark) throws RemoteException {

        RemoteException lastFailure = null;

        for (int attempt = 1;
             attempt <= MAX_ATTEMPTS;
             attempt++) {

            try {
                System.out.println(
                    "Submitting mark (attempt "
                    + attempt + " of "
                    + MAX_ATTEMPTS + ")..."
                );

                service.submitMark(
                    requestId,
                    studentId,
                    unitCode,
                    mark
                );

                return;

            } catch (RemoteException e) {

                lastFailure = e;

                System.err.println(
                    "Submission attempt " + attempt
                    + " failed: " + e.getMessage()
                );

                if (attempt == MAX_ATTEMPTS) {
                    break;
                }

                try {
                    Thread.sleep(RETRY_DELAY_MS * attempt);

                } catch (InterruptedException interrupted) {

                    Thread.currentThread().interrupt();

                    throw new RemoteException(
                        "Submission retry interrupted.",
                        interrupted
                    );
                }
            }
        }

        throw new RemoteException(
            "Submission failed after "
            + MAX_ATTEMPTS
            + " attempts. Request ID: "
            + requestId,
            lastFailure
        );
    }
}