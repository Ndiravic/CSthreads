package server;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class FailureLogger {

    public static synchronized void log(String message) {

        try (FileWriter writer =
                new FileWriter("failures.log", true)) {

            writer.write(
                LocalDateTime.now() + " - " + message
                + System.lineSeparator()
            );

        } catch (IOException e) {
            System.out.println("Could not write failure log.");
            e.printStackTrace();
        }
    }
}