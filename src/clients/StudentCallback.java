package clients;

import interfaces.StudentListener;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class StudentCallback extends UnicastRemoteObject
        implements StudentListener {

    public StudentCallback() throws RemoteException {
        super();
    }

    @Override
    public void markPublished(String unitCode)
            throws RemoteException {

        System.out.println();

        System.out.println(
            "================================"
        );

        System.out.println("NEW MARKS PUBLISHED!");

        System.out.println("Unit: " + unitCode);

        System.out.println(
            "Please log in to view your mark."
        );

        System.out.println(
            "================================"
        );

        System.out.println();
    }
}