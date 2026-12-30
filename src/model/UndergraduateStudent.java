package model;

/**
 * The credit limit of an undergraduate student depends on the GPA.
 *
 * @author Nurmukhammed Zholymbek
 */
public class UndergraduateStudent extends Student {

    private double gpa;

    public UndergraduateStudent(String studentNo, String fullName, double gpa) throws InvalidStudentException {
        super(studentNo, fullName);
        setGpa(gpa);
    }

    @Override
    public int getCreditLimit() {
        if (gpa >= 3.0) {
            return 21;
        } else if (gpa >= 2.0) {
            return 18;
        } else {
            return 12;
        }
    }

    @Override
    public String getType() {
        return "Undergraduate";
    }

    @Override
    public String toCsv() {
        return "UNDERGRADUATE," + getStudentNo() + "," + getFullName() + "," + gpa;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) throws InvalidStudentException {
        // parseDouble accepts the text "NaN", so it is checked too
        if (Double.isNaN(gpa) || gpa < 0 || gpa > 4) {
            throw new InvalidStudentException("GPA must be between 0.0 and 4.0.");
        }
        this.gpa = gpa;
    }
}
