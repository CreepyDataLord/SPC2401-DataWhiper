package kyu.grade.server;

import kyu.grade.common.GradeService;
import kyu.grade.common.InvalidMarkException;
import kyu.grade.common.MarkNotFoundException;
import kyu.grade.common.StudentListener;

import java.util.logging.Logger;

public class GradeServiceImpl implements GradeService {
    private static final Logger LOG = Logger.getLogger(GradeServiceImpl.class.getName());

    private final MarkStore store;
    private final Notifier notifier;
    private final int defaultLeaseSeconds;

    public GradeServiceImpl(MarkStore store, Notifier notifier, int defaultLeaseSeconds) {
        this.store = store;
        this.notifier = notifier;
        this.defaultLeaseSeconds = defaultLeaseSeconds;
    }

    @Override
    public void submitMark(String studentId, String unitCode, int mark) throws InvalidMarkException {
        store.put(studentId, unitCode, mark);
        LOG.info("submitMark " + studentId + " " + unitCode + " " + mark);
    }

    @Override
    public void submitMark(String requestId, String studentId, String unitCode, int mark)
            throws InvalidMarkException {
        // TODO (fault-handling phase): remember requestId so a retried call applies once.
        submitMark(studentId, unitCode, mark);
    }

    @Override
    public int getMark(String studentId, String unitCode) throws MarkNotFoundException {
        return store.get(studentId, unitCode);
    }

    /** Deliberately NOT synchronized: no lock is held while callbacks run (the fix for 4.2). */
    @Override
    public void publishMarks(String unitCode) {
        LOG.info("publishMarks " + unitCode);
        notifier.notifyStudents(unitCode, store.studentsWithMarks(unitCode));
    }

    @Override
    public void subscribe(String studentId, StudentListener listener) {
        notifier.subscribe(studentId, listener, defaultLeaseSeconds);
    }

    @Override
    public void subscribe(String studentId, StudentListener listener, int leaseSeconds) {
        notifier.subscribe(studentId, listener, leaseSeconds);
    }

    @Override
    public void unsubscribe(String studentId) {
        notifier.unsubscribe(studentId);
    }
}