package interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GradeService extends Remote {

    // Original assignment method
    void submitMark(String studentId, String unitCode, int mark)
            throws RemoteException;

    // Extended method with request ID for safe retries
    void submitMark(String requestId, String studentId,
                    String unitCode, int mark)
            throws RemoteException;

    int getMark(String studentId, String unitCode)
            throws RemoteException;

    void publishMarks(String unitCode)
            throws RemoteException;

    // Original assignment subscription method
    void subscribe(String studentId, StudentListener listener)
            throws RemoteException;

    // Extended method supporting subscription leases
    void subscribe(String studentId, StudentListener listener,
                   long leaseMillis)
            throws RemoteException;

    void unsubscribe(String studentId)
            throws RemoteException;
}