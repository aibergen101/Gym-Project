package model;

/**
 * Thrown by the Training classes when the input data is wrong.
 *
 * @author TODO_NAME_SURNAME
 */
public class InvalidTrainingException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidTrainingException(String message) {
        super(message);
    }
}
