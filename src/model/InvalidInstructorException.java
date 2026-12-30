package model;

/**
 * Wrong instructor data.
 *
 * @author Nurmukhammed Zholymbek
 */
public class InvalidInstructorException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInstructorException(String message) {
        super(message);
    }
}
