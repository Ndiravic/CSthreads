package server;

import interfaces.GradeService;
import interfaces.StudentListener;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class GradeServiceImpl extends UnicastRemoteObject
        implements GradeService {

    private HashMap<String, Integer> marks;
    private HashMap<String, StudentListener> subscribers;

    public GradeServiceImpl() throws RemoteException {
        marks = new HashMap<>();
        subscribers = new HashMap<>();
    }

    @Override
    public synchronized void submitMark(String studentId, String unitCode, int mark)
            throws RemoteException {

        String key = studentId + ":" + unitCode;
        marks.put(key, mark);

        System.out.println("Mark submitted for " + studentId);
    }

    @Override
    public synchronized int getMark(String studentId, String unitCode)
            throws RemoteException {

        String key = studentId + ":" + unitCode;

        if (marks.containsKey(key)) {
            return marks.get(key);
        }

        return -1;
    }

    @Override
    public void publishMarks(String unitCode) throws RemoteException {

        System.out.println("Publishing marks for " + unitCode);

        for (Map.Entry<String, StudentListener> entry
                : subscribers.entrySet()) {

            try {
                entry.getValue().markPublished(unitCode);

            } catch (RemoteException e) {
                System.out.println(
                    "Could not notify " + entry.getKey()
                );
            }
        }
    }

    @Override
    public synchronized void subscribe(
            String studentId, StudentListener listener)
            throws RemoteException {

        subscribers.put(studentId, listener);

        System.out.println(studentId + " subscribed successfully.");
    }

    @Override
    public synchronized void unsubscribe(String studentId)
            throws RemoteException {

        subscribers.remove(studentId);

        System.out.println(studentId + " unsubscribed.");
    }
}