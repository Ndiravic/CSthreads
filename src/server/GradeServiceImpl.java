package server;

import interfaces.GradeService;
import interfaces.StudentListener;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;

public class GradeServiceImpl extends UnicastRemoteObject
        implements GradeService {

    private HashMap<String, Integer> marks;

    public GradeServiceImpl() throws RemoteException {
        marks = new HashMap<>();
    }

    @Override
    public void submitMark(String studentId, String unitCode, int mark)
            throws RemoteException {}

    @Override
    public int getMark(String studentId, String unitCode)
            throws RemoteException {
                return -1;
            }

    @Override
    public void publishMarks(String unitCode)
            throws RemoteException {}

    @Override
    public void subscribe(String studentId, StudentListener listener)
            throws RemoteException {}

    @Override
    public void unsubscribe(String studentId)
            throws RemoteException {}
}