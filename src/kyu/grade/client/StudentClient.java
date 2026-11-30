package kyu.grade.client;

import kyu.grade.common.*;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

public class StudentClient {

    private static class Listener implements StudentListener {
        private final GradeService svc;
        private final String studentId;

        Listener(GradeService svc, String studentId) {
            this.svc = svc;
            this.studentId = studentId;
        }

        @Override
        public void markPublished(String unitCode) {
            System.out.println("[notification] marks published for " + unitCode);
            try {
                // Calling back into the server here is safe because publishMarks holds no lock (4.2 fix).
                System.out.println("[notification] your mark: " + svc.getMark(studentId, unitCode));
            } catch (MarkNotFoundException e) {
                System.out.println("[notification] no mark found: " + e.getMessage());
            } catch (RemoteException e) {
                System.err.println("[notification] could not fetch mark: " + e);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: StudentClient <studentId> [leaseSeconds]");
            return;
        }
        String studentId = args[0];
        int lease = args.length > 1 ? Integer.parseInt(args[1]) : 0;   // 0 = server default

        Registry registry = LocateRegistry.getRegistry(Config.host(), Config.port());
        GradeService svc = (GradeService) registry.lookup(Config.serviceName());

        Listener listener = new Listener(svc, studentId);
        StudentListener stub = (StudentListener) UnicastRemoteObject.exportObject(listener, 0);

        svc.subscribe(studentId, stub, lease);
        System.out.println("Subscribed as " + studentId + ". Commands: get <unit> | resub | quit");

        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String[] cmd = in.nextLine().trim().split("\\s+");
            try {
                if (cmd[0].equals("quit")) break;
                else if (cmd[0].equals("resub")) { svc.subscribe(studentId, stub, lease); System.out.println("Re-subscribed"); }
                else if (cmd[0].equals("get") && cmd.length > 1) System.out.println("Mark = " + svc.getMark(studentId, cmd[1]));
            } catch (MarkNotFoundException e) {
                System.out.println("No mark: " + e.getMessage());
            } catch (RemoteException e) {
                System.err.println("Remote failure: " + e);
            }
        }

        svc.unsubscribe(studentId);
        UnicastRemoteObject.unexportObject(listener, true);
        System.out.println("Unsubscribed. Bye.");
    }
}