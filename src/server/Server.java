package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {

    public static void main(String[] args) {

        try {

            int port = 1099;

            if (args.length > 0) {
                port = Integer.parseInt(args[0]);
            }

            Registry registry =
                    LocateRegistry.createRegistry(port);

            GradeServiceImpl service =
                    new GradeServiceImpl();

            registry.rebind("KYUCampusGrade", service);

            System.out.println(
                "KYUCampusGrade Server is running..."
            );

            System.out.println(
                "Registry port: " + port
            );

            System.out.println(
                "Waiting for clients..."
            );

        } catch (Exception e) {

            FailureLogger.log(
                "Server startup failure: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}