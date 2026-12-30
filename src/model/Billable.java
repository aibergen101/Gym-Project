package model;

/**
 * Something the gym earns money from. Implemented by both modules.
 *
 * @author TODO_NAME_SURNAME
 */
public interface Billable {

    /** Returns the amount the gym receives for this object. */
    double getAmount();
}
