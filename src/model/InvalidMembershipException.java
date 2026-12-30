package model;

/**
 * Thrown by the Membership classes when the input data is wrong.
 *
 * @author TODO_NAME_SURNAME
 */
public class InvalidMembershipException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidMembershipException(String message) {
        super(message);
    }
}
