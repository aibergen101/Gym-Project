package model;

/**
 * Gets a fixed salary and a bonus for the years of work.
 *
 * @author Nurmukhammed Zholymbek
 */
public class FullTimeInstructor extends Instructor {

    private static final int BONUS_PER_YEAR = 2; // percent
    private static final int MAX_BONUS = 20; // percent

    private int baseSalary;
    private int yearsOfWork;

    public FullTimeInstructor(int staffNo, String fullName, int baseSalary, int yearsOfWork)
            throws InvalidInstructorException {
        super(staffNo, fullName);
        setBaseSalary(baseSalary);
        setYearsOfWork(yearsOfWork);
    }

    /** Base salary plus 2% for each year, but not more than 20%. */
    @Override
    public double calculateSalary() {
        int bonus = Math.min(yearsOfWork * BONUS_PER_YEAR, MAX_BONUS);
        return baseSalary * (100 + bonus) / 100.0;
    }

    @Override
    public String getType() {
        return "Full-time";
    }

    @Override
    public String toCsv() {
        return "FULLTIME," + getStaffNo() + "," + getFullName() + "," + baseSalary + "," + yearsOfWork;
    }

    public int getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(int baseSalary) throws InvalidInstructorException {
        if (baseSalary < 500 || baseSalary > 10000) {
            throw new InvalidInstructorException("Base salary must be between 500 and 10000.");
        }
        this.baseSalary = baseSalary;
    }

    public int getYearsOfWork() {
        return yearsOfWork;
    }

    public void setYearsOfWork(int yearsOfWork) throws InvalidInstructorException {
        if (yearsOfWork < 0 || yearsOfWork > 50) {
            throw new InvalidInstructorException("Years of work must be between 0 and 50.");
        }
        this.yearsOfWork = yearsOfWork;
    }
}
