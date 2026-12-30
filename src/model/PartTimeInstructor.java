package model;

/**
 * Is paid only for the hours of teaching.
 *
 * @author Nurmukhammed Zholymbek
 */
public class PartTimeInstructor extends Instructor {

    private static final int WEEKS_IN_MONTH = 4;

    private int hourlyRate;
    private int weeklyHours;

    public PartTimeInstructor(int staffNo, String fullName, int hourlyRate, int weeklyHours)
            throws InvalidInstructorException {
        super(staffNo, fullName);
        setHourlyRate(hourlyRate);
        setWeeklyHours(weeklyHours);
    }

    /** Hourly rate multiplied by the hours of 4 weeks. */
    @Override
    public double calculateSalary() {
        return hourlyRate * weeklyHours * WEEKS_IN_MONTH;
    }

    @Override
    public String getType() {
        return "Part-time";
    }

    @Override
    public String toCsv() {
        return "PARTTIME," + getStaffNo() + "," + getFullName() + "," + hourlyRate + "," + weeklyHours;
    }

    public int getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(int hourlyRate) throws InvalidInstructorException {
        if (hourlyRate < 5 || hourlyRate > 200) {
            throw new InvalidInstructorException("Hourly rate must be between 5 and 200.");
        }
        this.hourlyRate = hourlyRate;
    }

    public int getWeeklyHours() {
        return weeklyHours;
    }

    public void setWeeklyHours(int weeklyHours) throws InvalidInstructorException {
        if (weeklyHours < 1 || weeklyHours > 20) {
            throw new InvalidInstructorException("Weekly hours must be between 1 and 20.");
        }
        this.weeklyHours = weeklyHours;
    }
}
