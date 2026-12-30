package model;

/**
 * Observer: the DataStore calls dataChanged() after every change of the data.
 *
 * @author TODO_NAME_SURNAME
 */
public interface DataObserver {

    void dataChanged();
}
