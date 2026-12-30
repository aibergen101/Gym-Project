package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves the DataStore to CSV files in the "data" folder and loads it back.
 *
 * @author Nurmukhammed Zholymbek
 */
public class FileStorage {

    private static final Path FOLDER = Path.of("data");
    private static final String STUDENTS = "students.csv";
    private static final String INSTRUCTORS = "instructors.csv";
    private static final String COURSES = "courses.csv";
    private static final String REGISTRATIONS = "registrations.csv";

    private final DataStore store = DataStore.getInstance();
    private final List<String> errors = new ArrayList<>();

    public void save() throws IOException {
        Files.createDirectories(FOLDER);
        writeFile(STUDENTS, store.getStudents());
        writeFile(INSTRUCTORS, store.getInstructors());
        writeFile(COURSES, store.getCourses());
        writeFile(REGISTRATIONS, store.getRegistrations());
        store.setUnsaved(false);
    }

    /**
     * Loads all files and returns the list of errors. A wrong line is skipped.
     * The order is important: a course needs its instructor, and a registration
     * needs its student and course.
     */
    public List<String> load() {
        errors.clear();
        loadStudents();
        loadInstructors();
        loadCourses();
        loadRegistrations();
        store.setUnsaved(false);
        return errors;
    }

    /** Works for every module, because all of them implement CsvRecord. */
    private void writeFile(String fileName, List<? extends CsvRecord> records) throws IOException {
        List<String> lines = new ArrayList<>();
        for (CsvRecord record : records) {
            lines.add(record.toCsv());
        }
        Files.write(FOLDER.resolve(fileName), lines);
    }

    /** Returns the lines of the file, or an empty list if there is no file. */
    private List<String> readFile(String fileName) {
        List<String> lines = new ArrayList<>();
        Path file = FOLDER.resolve(fileName);
        if (Files.exists(file)) {
            try {
                for (String line : Files.readAllLines(file)) {
                    if (!line.isBlank()) {
                        lines.add(line);
                    }
                }
            } catch (IOException e) {
                errors.add(fileName + ": the file cannot be read");
            }
        }
        return lines;
    }

    private void loadStudents() {
        for (String line : readFile(STUDENTS)) {
            String[] parts = line.split(",");
            try {
                if (parts.length == 4 && parts[0].equals("UNDERGRADUATE")) {
                    store.addStudent(new UndergraduateStudent(parts[1], parts[2], Double.parseDouble(parts[3])));
                } else if (parts.length == 4 && parts[0].equals("GRADUATE")) {
                    store.addStudent(new GraduateStudent(parts[1], parts[2], Integer.parseInt(parts[3])));
                } else {
                    throw new InvalidStudentException("Wrong line format.");
                }
            } catch (InvalidStudentException | NumberFormatException e) {
                addError(STUDENTS, line, e);
            }
        }
    }

    private void loadInstructors() {
        for (String line : readFile(INSTRUCTORS)) {
            String[] parts = line.split(",");
            try {
                if (parts.length == 5 && parts[0].equals("FULLTIME")) {
                    store.addInstructor(new FullTimeInstructor(Integer.parseInt(parts[1]), parts[2],
                            Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
                } else if (parts.length == 5 && parts[0].equals("PARTTIME")) {
                    store.addInstructor(new PartTimeInstructor(Integer.parseInt(parts[1]), parts[2],
                            Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
                } else {
                    throw new InvalidInstructorException("Wrong line format.");
                }
            } catch (InvalidInstructorException | NumberFormatException e) {
                addError(INSTRUCTORS, line, e);
            }
        }
    }

    private void loadCourses() {
        for (String line : readFile(COURSES)) {
            String[] parts = line.split(",");
            try {
                if (parts.length == 6 && parts[0].equals("LECTURE")) {
                    store.addCourse(new LectureCourse(parts[1], parts[2], Integer.parseInt(parts[3]),
                            store.findInstructor(Integer.parseInt(parts[4])), Integer.parseInt(parts[5])));
                } else if (parts.length == 6 && parts[0].equals("LAB")) {
                    store.addCourse(new LabCourse(parts[1], parts[2], Integer.parseInt(parts[3]),
                            store.findInstructor(Integer.parseInt(parts[4])), Integer.parseInt(parts[5])));
                } else {
                    throw new InvalidCourseException("Wrong line format.");
                }
            } catch (InvalidCourseException | NumberFormatException e) {
                addError(COURSES, line, e);
            }
        }
    }

    private void loadRegistrations() {
        for (String line : readFile(REGISTRATIONS)) {
            String[] parts = line.split(",");
            try {
                if (parts.length == 4 && parts[0].equals("REGULAR")) {
                    store.addRegistration(new RegularRegistration(store.findStudent(parts[1]),
                            store.findCourse(parts[2]), Integer.parseInt(parts[3])));
                } else if (parts.length == 4 && parts[0].equals("RETAKE")) {
                    store.addRegistration(new RetakeRegistration(store.findStudent(parts[1]),
                            store.findCourse(parts[2]), Integer.parseInt(parts[3])));
                } else {
                    throw new InvalidRegistrationException("Wrong line format.");
                }
            } catch (InvalidRegistrationException | NumberFormatException e) {
                addError(REGISTRATIONS, line, e);
            }
        }
    }

    private void addError(String fileName, String line, Exception e) {
        errors.add(fileName + ": " + line + " (" + e.getMessage() + ")");
    }
}
