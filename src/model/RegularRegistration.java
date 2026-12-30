package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public class RegularRegistration extends Registration {

    private int scholarship;

    public RegularRegistration(Student student, Course course, int scholarship) throws InvalidRegistrationException {
        super(student, course);
        setScholarship(scholarship);
    }

    @Override
    public double calculateFee() {
        return getFullPrice() * (100 - scholarship) / 100.0;
    }

    @Override
    public String getType() {
        return "Regular";
    }

    @Override
    public String toCsv() {
        return "REGULAR," + getStudent().getStudentNo() + "," + getCourse().getCode() + "," + scholarship;
    }

    public int getScholarship() {
        return scholarship;
    }

    public void setScholarship(int scholarship) throws InvalidRegistrationException {
        if (scholarship < 0 || scholarship > 100) {
            throw new InvalidRegistrationException("Scholarship must be between 0 and 100 percent.");
        }
        this.scholarship = scholarship;
    }
}
