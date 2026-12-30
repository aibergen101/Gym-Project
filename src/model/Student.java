package model;

/**
 * @author Nurmukhammed Zholymbek
 */
public abstract class Student implements CsvRecord {

    private String studentNo;
    private String fullName;

    protected Student(String studentNo, String fullName) throws InvalidStudentException {
        setStudentNo(studentNo);
        setFullName(fullName);
    }

    public abstract int getCreditLimit();

    public abstract String getType();

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) throws InvalidStudentException {
        if (studentNo == null || !studentNo.trim().matches("[0-9]{8}")) {
            throw new InvalidStudentException("Student number must have exactly 8 digits.");
        }
        this.studentNo = studentNo.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws InvalidStudentException {
        if (fullName == null || fullName.isBlank()) {
            throw new InvalidStudentException("Student name is empty.");
        }
        if (fullName.contains(",")) {
            throw new InvalidStudentException("Student name cannot contain a comma.");
        }
        this.fullName = fullName.trim();
    }

    @Override
    public String toString() {
        return studentNo + " " + fullName;
    }
}
