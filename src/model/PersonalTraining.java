package model;

/**
 * One client with one trainer. The cost depends on the time.
 *
 * @author TODO_NAME_SURNAME
 */
public class PersonalTraining extends Training {

    private double hourlyRate;

    public PersonalTraining(String title, String trainerName, int durationMinutes, double hourlyRate)
            throws InvalidTrainingException {
        super(title, trainerName, durationMinutes);
        setHourlyRate(hourlyRate);
    }

    /** Hourly rate multiplied by the duration in hours. */
    @Override
    public double calculateCost() {
        return hourlyRate * getDurationMinutes() / 60.0;
    }

    @Override
    public String getType() {
        return "Personal";
    }

    @Override
    public String getDetails() {
        return hourlyRate + " per hour";
    }

    @Override
    public String toCsv() {
        return "PERSONAL;" + getTitle() + ";" + getTrainerName() + ";" + getDurationMinutes() + ";" + hourlyRate;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) throws InvalidTrainingException {
        // written with "!" so that NaN (not a number) is also rejected
        if (!(hourlyRate > 0 && hourlyRate <= 500)) {
            throw new InvalidTrainingException("Hourly rate must be greater than 0 and at most 500.");
        }
        this.hourlyRate = hourlyRate;
    }
}
