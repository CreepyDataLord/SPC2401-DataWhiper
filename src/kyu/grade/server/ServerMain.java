package kyu.grade.server;

import kyu.grade.common.Config;
import kyu.grade.common.GradeService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        Notifier notifier = new Notifier(Config.poolSize(), Config.defaultLeaseSeconds());
        GradeServiceImpl impl = new GradeServiceImpl(new MarkStore(), notifier, Config.defaultLeaseSeconds());

        GradeService stub = (GradeService) UnicastRemoteObject.exportObject(impl, 0);
        Registry registry = LocateRegistry.getRegistry(Config.host(), Config.port());
        registry.rebind(Config.serviceName(), stub);

        System.out.println("GradeService bound as '" + Config.serviceName() + "' on "
                + Config.host() + ":" + Config.port());
    }
}