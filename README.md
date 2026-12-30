# Course Registration

CMPE313 / ISYE313 Object Oriented Programming, Fall 2026/2027, Term Project

A JavaFX program for the course registration of a university. The user can add, view,
delete and save students, instructors, courses and registrations.

## Team 46

| Student ID | Name | Modules |
|---|---|---|
| (in the Moodle ZIP) | Nurmukhammed Zholymbek | Student, Instructor, Course, Registration |

I did the project alone with the permission of the instructor.

## Modules

| Module | Classes | Different behavior |
|---|---|---|
| Student | `Student` (abstract) → `UndergraduateStudent`, `GraduateStudent` | `getCreditLimit()`: depends on the GPA / on the assistant hours |
| Instructor | `Instructor` (abstract) → `FullTimeInstructor`, `PartTimeInstructor` | `calculateSalary()`: base salary with a bonus / hours × rate |
| Course | `Course` (abstract) → `LectureCourse`, `LabCourse` | `getCapacity()`: 90% of the seats / 2 students per computer, at most 30 |
| Registration | `Registration` (abstract) → `RegularRegistration`, `RetakeRegistration` | `calculateFee()`: price minus scholarship / price by attempt |

## How to run

Java 17 or newer on Windows is needed. The JavaFX files are in the `lib` folder.

Eclipse: File → Import → Existing Projects into Workspace, select this folder, then run
`src/app/Main.java` as a Java Application.

Terminal, from this folder:

```
javac -encoding UTF-8 -cp "lib/*" -d bin src/app/*.java src/model/*.java src/view/*.java
java -cp "bin;lib/*" app.Main
```

The warning "Unsupported JavaFX configuration" in the console is normal.

Sample data is in the `data` folder. The class diagram is `uml-class-diagram.png`.

## Requirement map

| Req. | Where |
|---|---|
| R1 | All fields in `model` are private. The setters check the data and the constructors call the setters, for example `model/Student.java`, `setStudentNo()`, `setFullName()` |
| R2 | `model/Student.java`, `model/Instructor.java`, `model/Course.java`, `model/Registration.java` are abstract, each has 2 subclasses (table above). The subclass constructors call `super(...)` |
| R3 | Method `updateTotal()` in each tab: `view/StudentTab.java` loops over `List<Student>` and calls `getCreditLimit()`; `view/InstructorTab.java`, `List<Instructor>`, `calculateSalary()`; `view/CourseTab.java`, `List<Course>`, `getCapacity()`; `view/RegistrationTab.java`, `List<Registration>`, `calculateFee()` |
| R4 | `model/CsvRecord.java`, implemented by `Student`, `Instructor`, `Course`, `Registration`; used in `model/FileStorage.java`, `writeFile()` |
| R5 | `model/DataStore.java`: `ArrayList` fields `students`, `instructors`, `courses`, `registrations`, `listeners` with generic types |
| R6 | `model/InvalidStudentException.java`, `InvalidInstructorException.java`, `InvalidCourseException.java`, `InvalidRegistrationException.java`. Thrown in the setters of the module, and for students, instructors and courses also in `model/DataStore.java`; caught in `onAdd()` of the tab of the module (and in `onDelete()` of the Student, Instructor and Course tabs), shown by `view/Dialogs.java`, `showError()` |
| R7 | `model/FileStorage.java`, `save()` and `load()`, called in `view/MainWindow.java`. A missing file is checked in `readFile()` |
| R8 | `view/MainWindow.java`, `start()`: TabPane with 4 tabs. Each tab class has the form and buttons in `createForm()` and the TableView columns in `createColumns()`. Event handlers are lambdas |
| R9 | Package `model` has no javafx imports. GUI classes are in the package `view` |
| R10 | Singleton: `model/DataStore.java`, private constructor and `getInstance()`. Observer: `model/DataListener.java`; `DataStore.dataChanged()` calls `onDataChanged()` of every tab; the tabs are added in `view/MainWindow.java`, `start()` |
| R11 | `uml-class-diagram.png`, `README.md` |
