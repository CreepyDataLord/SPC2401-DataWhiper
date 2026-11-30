package kyu.grade.common;

public class MarkNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public MarkNotFoundException(String message) {
        super(message);
    }
}