package model;

/**
 * Module 2: a training that the gym sells.
 *
 * @author TODO_NAME_SURNAME
 */
public abstract class Training implements Billable {

    private String title;
    private String trainerName;
    private int durationMinutes;

    protected Training(String title, String trainerName, int durationMinutes) throws InvalidTrainingException {
        setTitle(title);
        setTrainerName(trainerName);
        setDurationMinutes(durationMinutes);
    }

    /** Every training type has its own cost rule. */
    public abstract double calculateCost();

    public abstract String getType();

    public abstract String getDetails();

    /** Returns this object as one line of the CSV file. */
    public abstract String toCsv();

    @Override
    public double getAmount() {
        return calculateCost();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidTrainingException {
        checkText(title, "Title");
        this.title = title.trim();
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) throws InvalidTrainingException {
        checkText(trainerName, "Trainer name");
        this.trainerName = trainerName.trim();
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) throws InvalidTrainingException {
        if (durationMinutes < 15 || durationMinutes > 180) {
            throw new InvalidTrainingException("Duration must be between 15 and 180 minutes.");
        }
        this.durationMinutes = durationMinutes;
    }

    private static void checkText(String text, String fieldName) throws InvalidTrainingException {
        if (text == null || text.isBlank()) {
            throw new InvalidTrainingException(fieldName + " cannot be empty.");
        }
        // ';' separates the values in the CSV file, so it is not allowed in text
        if (text.contains(";")) {
            throw new InvalidTrainingException(fieldName + " cannot contain ';'.");
        }
    }
}
