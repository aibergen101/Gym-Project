package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps all the lists of the application. There is only one DataStore (Singleton).
 * It tells the listeners about every change (Observer).
 *
 * @author Nurmukhammed Zholymbek
 */
public class DataStore {

    private static DataStore instance;

    private final List<Student> students = new ArrayList<>();
    private final List<Instructor> instructors = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Registration> registrations = new ArrayList<>();
    private final List<DataListener> listeners = new ArrayList<>();
    private boolean unsaved = false;

    private DataStore() {
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // ----- students -----

    /** The get methods return a copy, so the lists can be changed only in this class. */
    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public Student findStudent(String studentNo) {
        for (Student student : students) {
            if (student.getStudentNo().equals(studentNo)) {
                return student;
            }
        }
        return null;
    }

    public void addStudent(Student student) throws InvalidStudentException {
        if (findStudent(student.getStudentNo()) != null) {
            throw new InvalidStudentException("Student number " + student.getStudentNo() + " already exists.");
        }
        students.add(student);
        dataChanged();
    }

    public void deleteStudent(Student student) throws InvalidStudentException {
        for (Registration registration : registrations) {
            if (registration.getStudent() == student) {
                throw new InvalidStudentException("This student has registrations. Delete them first.");
            }
        }
        students.remove(student);
        dataChanged();
    }

    // ----- instructors -----

    public List<Instructor> getInstructors() {
        return new ArrayList<>(instructors);
    }

    public Instructor findInstructor(int staffNo) {
        for (Instructor instructor : instructors) {
            if (instructor.getStaffNo() == staffNo) {
                return instructor;
            }
        }
        return null;
    }

    public void addInstructor(Instructor instructor) throws InvalidInstructorException {
        if (findInstructor(instructor.getStaffNo()) != null) {
            throw new InvalidInstructorException("Staff number " + instructor.getStaffNo() + " already exists.");
        }
        instructors.add(instructor);
        dataChanged();
    }

    public void deleteInstructor(Instructor instructor) throws InvalidInstructorException {
        for (Course course : courses) {
            if (course.getInstructor() == instructor) {
                throw new InvalidInstructorException("This instructor teaches " + course.getCode()
                        + ". Delete the course first.");
            }
        }
        instructors.remove(instructor);
        dataChanged();
    }

    // ----- courses -----

    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public Course findCourse(String code) {
        for (Course course : courses) {
            if (course.getCode().equals(code)) {
                return course;
            }
        }
        return null;
    }

    public void addCourse(Course course) throws InvalidCourseException {
        if (findCourse(course.getCode()) != null) {
            throw new InvalidCourseException("Course " + course.getCode() + " already exists.");
        }
        courses.add(course);
        dataChanged();
    }

    public void deleteCourse(Course course) throws InvalidCourseException {
        for (Registration registration : registrations) {
            if (registration.getCourse() == course) {
                throw new InvalidCourseException("This course has registrations. Delete them first.");
            }
        }
        courses.remove(course);
        dataChanged();
    }

    // ----- registrations -----

    public List<Registration> getRegistrations() {
        return new ArrayList<>(registrations);
    }

    /** Checks the places in the course and the credit limit of the student. */
    public void addRegistration(Registration registration) throws InvalidRegistrationException {
        Student student = registration.getStudent();
        Course course = registration.getCourse();
        int studentsInCourse = 0;
        int creditsOfStudent = 0;

        for (Registration other : registrations) {
            if (other.getStudent() == student && other.getCourse() == course) {
                throw new InvalidRegistrationException("The student is already registered for " + course.getCode() + ".");
            }
            if (other.getCourse() == course) {
                studentsInCourse++;
            }
            if (other.getStudent() == student) {
                creditsOfStudent += other.getCourse().getCredits();
            }
        }

        if (studentsInCourse >= course.getCapacity()) {
            throw new InvalidRegistrationException("Course " + course.getCode() + " is full.");
        }
        if (creditsOfStudent + course.getCredits() > student.getCreditLimit()) {
            throw new InvalidRegistrationException("The credit limit of the student is " + student.getCreditLimit()
                    + ", and " + creditsOfStudent + " credits are already used.");
        }
        registrations.add(registration);
        dataChanged();
    }

    public void deleteRegistration(Registration registration) {
        registrations.remove(registration);
        dataChanged();
    }

    // ----- observer -----

    public void addListener(DataListener listener) {
        listeners.add(listener);
    }

    private void dataChanged() {
        unsaved = true;
        for (DataListener listener : listeners) {
            listener.onDataChanged();
        }
    }

    /** True if something changed after the last save or load. */
    public boolean isUnsaved() {
        return unsaved;
    }

    public void setUnsaved(boolean unsaved) {
        this.unsaved = unsaved;
    }
}
