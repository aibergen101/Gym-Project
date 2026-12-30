package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public abstract class Course implements CsvRecord {

    private String code;
    private String title;
    private int credits;
    private Instructor instructor;

    protected Course(String code, String title, int credits, Instructor instructor) throws InvalidCourseException {
        setCode(code);
        setTitle(title);
        setCredits(credits);
        setInstructor(instructor);
    }

    public abstract int getCapacity();

    public abstract String getType();

    public String getCode() {
        return code;
    }

    public void setCode(String code) throws InvalidCourseException {
        if (code == null || !code.trim().matches("[A-Z]{4}[0-9]{3}")) {
            throw new InvalidCourseException("Course code must be 4 capital letters and 3 digits, like CMPE313.");
        }
        this.code = code.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidCourseException {
        if (title == null || title.isBlank()) {
            throw new InvalidCourseException("Course title is empty.");
        }
        if (title.contains(",")) {
            throw new InvalidCourseException("Course title cannot contain a comma.");
        }
        this.title = title.trim();
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) throws InvalidCourseException {
        if (credits < 1 || credits > 6) {
            throw new InvalidCourseException("Credits must be between 1 and 6.");
        }
        this.credits = credits;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) throws InvalidCourseException {
        if (instructor == null) {
            throw new InvalidCourseException("Course must have an instructor.");
        }
        this.instructor = instructor;
    }

    @Override
    public String toString() {
        return code + " " + title;
    }
}
