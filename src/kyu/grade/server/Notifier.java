package kyu.grade.server;

import kyu.grade.common.StudentListener;

import java.rmi.RemoteException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class Notifier {
    private static final Logger LOG = Logger.getLogger(Notifier.class.getName());

    private record Subscription(StudentListener listener, long expiresAtMillis) {}

    private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();
    private final ExecutorService pool;
    private final int defaultLeaseSeconds;

    public Notifier(int poolSize, int defaultLeaseSeconds) {
        this.defaultLeaseSeconds = defaultLeaseSeconds;
        AtomicInteger n = new AtomicInteger();
        this.pool = Executors.newFixedThreadPool(poolSize, r -> {
            Thread t = new Thread(r, "notifier-" + n.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
    }

    public void subscribe(String studentId, StudentListener listener, int leaseSeconds) {
        int lease = leaseSeconds > 0 ? leaseSeconds : defaultLeaseSeconds;
        subscriptions.put(studentId, new Subscription(listener, System.currentTimeMillis() + lease * 1000L));
        LOG.info("Subscribed " + studentId + " lease=" + lease + "s");
    }

    public void unsubscribe(String studentId) {
        subscriptions.remove(studentId);
        LOG.info("Unsubscribed " + studentId);
    }

    public int subscriberCount() {
        return subscriptions.size();
    }

    /** Returns immediately; callbacks run on the pool, so the caller is never blocked by a slow client. */
    public void notifyStudents(String unitCode, Collection<String> studentIds) {
        long now = System.currentTimeMillis();
        for (String id : studentIds) {
            Subscription s = subscriptions.get(id);
            if (s == null) continue;
            if (s.expiresAtMillis() < now) {
                subscriptions.remove(id, s);
                LOG.info("Lease expired, removed " + id);
                continue;
            }
            pool.execute(() -> deliver(id, s, unitCode));
        }
    }

    private void deliver(String id, Subscription s, String unitCode) {
        try {
            s.listener().markPublished(unitCode);
        } catch (RemoteException e) {
            subscriptions.remove(id, s);
            LOG.warning("Listener unreachable, removed " + id + ": " + e.getClass().getSimpleName());
        } catch (RuntimeException e) {
            LOG.warning("Callback failed for " + id + ": " + e);
        }
    }

    public void shutdown() {
        pool.shutdown();
    }
}