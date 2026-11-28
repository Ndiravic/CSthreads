package clients;

import interfaces.GradeService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

public class StudentClient {

    public static void main(String[] args) {

        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1
                ? Integer.parseInt(args[1]) : 1099;

        StudentCallback callback = null;

        try {

            Registry registry =
                    LocateRegistry.getRegistry(host, port);

            GradeService service =
                    (GradeService) registry.lookup(
                        "KYUCampusGrade"
                    );

            Scanner input = new Scanner(System.in);

            System.out.println(
                "Student connected successfully!"
            );

            System.out.print("Enter Student ID: ");
            String studentId = input.nextLine();

            System.out.print("Enter Unit Code: ");
            String unitCode = input.nextLine();

            int mark = service.getMark(studentId, unitCode);

            if (mark == -1) {

                System.out.println(
                    "No mark found for this unit."
                );

            } else {

                System.out.println(
                    "Your mark is: " + mark
                );
            }

            callback = new StudentCallback();

            // Subscribe for five minutes
            service.subscribe(
                studentId, callback, 300000
            );

            System.out.println(
                "Subscription successful."
            );

            System.out.println(
                "You will receive mark publication notifications."
            );

            System.out.println(
                "Press ENTER to unsubscribe and exit."
            );

            input.nextLine();

            service.unsubscribe(studentId);

            System.out.println(
                "You have unsubscribed."
            );

            input.close();

        } catch (Exception e) {

            System.out.println(
                "Student client error: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {

            if (callback != null) {

                try {

                    UnicastRemoteObject.unexportObject(
                        callback, true
                    );

                } catch (Exception e) {

                    System.out.println(
                        "Could not close callback object."
                    );
                }
            }
        }
    }
}