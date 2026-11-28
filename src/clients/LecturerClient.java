package clients;

import interfaces.GradeService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.UUID;

public class LecturerClient {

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

            String requestId = UUID.randomUUID().toString();

            service.submitMark(
                requestId, studentId, unitCode, mark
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
}