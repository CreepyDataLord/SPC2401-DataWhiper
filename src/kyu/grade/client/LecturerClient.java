package kyu.grade.client;

import kyu.grade.common.*;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class LecturerClient {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) { usage(); return; }

        Registry registry = LocateRegistry.getRegistry(Config.host(), Config.port());
        GradeService svc = (GradeService) registry.lookup(Config.serviceName());

        try {
            switch (args[0]) {
                case "submit" -> {
                    need(args, 4);
                    svc.submitMark(args[1], args[2], Integer.parseInt(args[3]));
                    System.out.println("Stored mark " + args[3] + " for " + args[1] + " in " + args[2]);
                }
                case "get" -> {
                    need(args, 3);
                    System.out.println("Mark = " + svc.getMark(args[1], args[2]));
                }
                case "publish" -> {
                    need(args, 2);
                    svc.publishMarks(args[1]);
                    System.out.println("Published " + args[1]);
                }
                default -> usage();
            }
        } catch (InvalidMarkException | MarkNotFoundException e) {
            System.err.println("Rejected: " + e.getMessage());
        } catch (RemoteException e) {
            System.err.println("Remote failure: " + e);
        }
    }

    private static void need(String[] args, int n) {
        if (args.length < n) { usage(); System.exit(1); }
    }

    private static void usage() {
        System.out.println("""
                Usage:
                  LecturerClient submit <studentId> <unitCode> <mark>
                  LecturerClient get <studentId> <unitCode>
                  LecturerClient publish <unitCode>""");
    }
}