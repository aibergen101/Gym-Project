package model;

/**
 * A course in a computer laboratory.
 *
 * @author Nurmukhammed Zholymbek
 */
public class LabCourse extends Course {

    private static final int STUDENTS_PER_COMPUTER = 2;
    private static final int MAX_GROUP = 30;

    private int computers;

    public LabCourse(String code, String title, int credits, Instructor instructor, int computers)
            throws InvalidCourseException {
        super(code, title, credits, instructor);
        setComputers(computers);
    }

    /** Two students share one computer, but a lab group is never bigger than 30. */
    @Override
    public int getCapacity() {
        return Math.min(computers * STUDENTS_PER_COMPUTER, MAX_GROUP);
    }

    @Override
    public String getType() {
        return "Lab";
    }

    @Override
    public String toCsv() {
        return "LAB," + getCode() + "," + getTitle() + "," + getCredits() + ","
                + getInstructor().getStaffNo() + "," + computers;
    }

    public int getComputers() {
        return computers;
    }

    public void setComputers(int computers) throws InvalidCourseException {
        if (computers < 1 || computers > 50) {
            throw new InvalidCourseException("Computers must be between 1 and 50.");
        }
        this.computers = computers;
    }
}
