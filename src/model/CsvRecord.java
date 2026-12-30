package model;

/**
 * An object that can be written to a CSV file. All four modules implement it,
 * so FileStorage needs only one method to save any list.
 *
 * @author Nurmukhammed Zholymbek
 */
public interface CsvRecord {

    /** Returns the object as one line of a CSV file. */
    String toCsv();
}
