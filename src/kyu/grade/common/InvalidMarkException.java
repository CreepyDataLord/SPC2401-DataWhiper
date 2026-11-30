package kyu.grade.common;

public class InvalidMarkException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidMarkException(String message) {
        super(message);
    }
}