package model;

/**
 * Wrong registration data, or a registration that breaks a rule.
 *
 * @author Nurmukhammed Zholymbek
 */
public class InvalidRegistrationException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidRegistrationException(String message) {
        super(message);
    }
}
