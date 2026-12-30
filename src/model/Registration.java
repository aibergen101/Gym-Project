package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public abstract class Registration implements CsvRecord {

    private static final int PRICE_PER_CREDIT = 50;

    private Student student;
    private Course course;

    protected Registration(Student student, Course course) throws InvalidRegistrationException {
        setStudent(student);
        setCourse(course);
    }

    public abstract double calculateFee();

    public abstract String getType();

    protected int getFullPrice() {
        return course.getCredits() * PRICE_PER_CREDIT;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) throws InvalidRegistrationException {
        if (student == null) {
            throw new InvalidRegistrationException("Registration must have a student.");
        }
        this.student = student;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) throws InvalidRegistrationException {
        if (course == null) {
            throw new InvalidRegistrationException("Registration must have a course.");
        }
        this.course = course;
    }
}
