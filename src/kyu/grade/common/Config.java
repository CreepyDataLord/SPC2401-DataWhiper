package kyu.grade.common;

public final class Config {
    private Config() {}

    public static String host() {
        return System.getProperty("kyu.host", System.getenv().getOrDefault("KYU_HOST", "localhost"));
    }

    public static int port() {
        return Integer.parseInt(System.getProperty("kyu.port", System.getenv().getOrDefault("KYU_PORT", "1099")));
    }

    public static String serviceName() {
        return System.getProperty("kyu.service", "GradeService");
    }

    public static int poolSize() {
        return Integer.parseInt(System.getProperty("kyu.pool", "20"));
    }

    public static int defaultLeaseSeconds() {
        return Integer.parseInt(System.getProperty("kyu.lease", "3600"));
    }
}