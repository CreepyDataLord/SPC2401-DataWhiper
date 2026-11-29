package kyu.grade.server;

import kyu.grade.common.Config;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RegistryMain {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.createRegistry(Config.port());
        System.out.println("RMI registry running on port " + Config.port());
        Thread.currentThread().join();   // keep the process alive
        System.out.println(registry);    // keeps the reference reachable
    }
}