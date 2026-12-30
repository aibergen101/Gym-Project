package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public class RetakeRegistration extends Registration {

    private int attempt;

    public RetakeRegistration(Student student, Course course, int attempt) throws InvalidRegistrationException {
        super(student, course);
        setAttempt(attempt);
    }

    @Override
    public double calculateFee() {
        if (attempt == 2) {
            return getFullPrice() / 2.0;
        }
        return getFullPrice();
    }

    @Override
    public String getType() {
        return "Retake";
    }

    @Override
    public String toCsv() {
        return "RETAKE," + getStudent().getStudentNo() + "," + getCourse().getCode() + "," + attempt;
    }

    public int getAttempt() {
        return attempt;
    }

    public void setAttempt(int attempt) throws InvalidRegistrationException {
        if (attempt < 2 || attempt > 5) {
            throw new InvalidRegistrationException("Attempt must be between 2 and 5.");
        }
        this.attempt = attempt;
    }
}
