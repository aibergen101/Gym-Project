package model;

/**
 * Observer interface. DataStore calls onDataChanged() after each change.
 *
 * @author Nurmukhammed Zholymbek
 */
public interface DataListener {

    void onDataChanged();
}
