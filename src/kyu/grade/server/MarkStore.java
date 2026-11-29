package kyu.grade.server;

import kyu.grade.common.InvalidMarkException;
import kyu.grade.common.MarkNotFoundException;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class MarkStore {
    public static final int MIN_MARK = 0;
    public static final int MAX_MARK = 100;

    private final ConcurrentHashMap<String, Integer> marks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Set<String>> studentsByUnit = new ConcurrentHashMap<>();
    private final AtomicInteger submitted = new AtomicInteger();

    /** The separator avoids key clashes such as "KYU00"+"1SPC" vs "KYU001"+"SPC". */
    private static String key(String studentId, String unitCode) {
        return studentId + "|" + unitCode;
    }

    public static void validate(String studentId, String unitCode, int mark) throws InvalidMarkException {
        if (studentId == null || studentId.isBlank()) throw new InvalidMarkException("studentId is required");
        if (unitCode == null || unitCode.isBlank()) throw new InvalidMarkException("unitCode is required");
        if (mark < MIN_MARK || mark > MAX_MARK)
            throw new InvalidMarkException("mark must be between " + MIN_MARK + " and " + MAX_MARK + " but was " + mark);
    }

    public void put(String studentId, String unitCode, int mark) throws InvalidMarkException {
        validate(studentId, unitCode, mark);
        marks.put(key(studentId, unitCode), mark);
        studentsByUnit.computeIfAbsent(unitCode, u -> ConcurrentHashMap.newKeySet()).add(studentId);
        submitted.incrementAndGet();
    }

    public int get(String studentId, String unitCode) throws MarkNotFoundException {
        Integer mark = marks.get(key(studentId, unitCode));
        if (mark == null)
            throw new MarkNotFoundException("No mark for student " + studentId + " in unit " + unitCode);
        return mark;
    }

    public Set<String> studentsWithMarks(String unitCode) {
        return studentsByUnit.getOrDefault(unitCode, Collections.emptySet());
    }

    public int submittedCount() {
        return submitted.get();
    }
}