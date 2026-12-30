package model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton that keeps all the data of the application and notifies the
 * observers when the data changes.
 *
 * @author TODO_NAME_SURNAME
 */
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    private final List<Membership> memberships = new ArrayList<>();
    private final List<Training> trainings = new ArrayList<>();
    private final List<DataObserver> observers = new ArrayList<>();
    private final FileManager fileManager = new FileManager();
    private boolean changed = false;

    private DataStore() {
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    /** The returned list is read-only: data is changed only by the add/remove methods. */
    public List<Membership> getMemberships() {
        return Collections.unmodifiableList(memberships);
    }

    public List<Training> getTrainings() {
        return Collections.unmodifiableList(trainings);
    }

    /** Objects of both modules in one list, seen through the common interface. */
    public List<Billable> getBillables() {
        List<Billable> billables = new ArrayList<>();
        billables.addAll(memberships);
        billables.addAll(trainings);
        return billables;
    }

    public void addMembership(Membership membership) {
        memberships.add(membership);
        changed = true;
        notifyObservers();
    }

    public void removeMembership(Membership membership) {
        memberships.remove(membership);
        changed = true;
        notifyObservers();
    }

    public void addTraining(Training training) {
        trainings.add(training);
        changed = true;
        notifyObservers();
    }

    public void removeTraining(Training training) {
        trainings.remove(training);
        changed = true;
        notifyObservers();
    }

    public void addObserver(DataObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (DataObserver observer : observers) {
            observer.dataChanged();
        }
    }

    /** True when there are changes that are not saved yet. */
    public boolean isChanged() {
        return changed;
    }

    public void save() throws IOException {
        fileManager.saveMemberships(memberships);
        fileManager.saveTrainings(trainings);
        changed = false;
    }

    /** Loads all files. Returns the problems found (empty list = no problems). */
    public List<String> load() {
        List<String> problems = new ArrayList<>();
        memberships.clear();
        memberships.addAll(fileManager.loadMemberships(problems));
        trainings.clear();
        trainings.addAll(fileManager.loadTrainings(problems));
        changed = false;
        notifyObservers();
        return problems;
    }
}
