package kyu.grade.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GradeService extends Remote {

    void submitMark(String studentId, String unitCode, int mark)
            throws RemoteException, InvalidMarkException;

    /** Retry-safe variant: the same requestId is applied only once (added in the fault-handling phase). */
    void submitMark(String requestId, String studentId, String unitCode, int mark)
            throws RemoteException, InvalidMarkException;

    int getMark(String studentId, String unitCode)
            throws RemoteException, MarkNotFoundException;

    void publishMarks(String unitCode) throws RemoteException;

    /** Subscribes with the server's default lease. */
    void subscribe(String studentId, StudentListener listener) throws RemoteException;

    /** Subscribes with an explicit lease; the subscription expires after leaseSeconds. */
    void subscribe(String studentId, StudentListener listener, int leaseSeconds) throws RemoteException;

    void unsubscribe(String studentId) throws RemoteException;
}