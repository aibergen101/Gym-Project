# Gym

CMPE313 / ISYE313 Object Oriented Programming, Fall 2026/2027, Term Project.

A JavaFX desktop application that manages the memberships and trainings of a gym.
The user can add, view, delete and save data.

## Team

| Student ID | Name | Modules |
|---|---|---|
| TODO_STUDENT_ID | TODO_NAME_SURNAME | Membership, Training |

The project is done by one student with the permission of the instructor.

| Module | Classes | Different behavior |
|---|---|---|
| Membership | `Membership` (abstract) → `UnlimitedMembership`, `VisitPackMembership` | `calculatePrice()` |
| Training | `Training` (abstract) → `PersonalTraining`, `GroupTraining` | `calculateCost()` |

## How to run in Eclipse

1. File → Import → General → Existing Projects into Workspace, then select this folder.
2. Open `src/application/Main.java` and choose Run As → Java Application.

Java 17 or newer and Windows are needed. The JavaFX 21 files for Windows are already in the
`lib` folder, so no VM arguments are needed. The console shows the warning
"Unsupported JavaFX configuration"; the program works normally with it.

## Files

- `src`: the source code
- `data/memberships.csv`, `data/trainings.csv`: sample data, loaded when the program starts
- `uml-class-diagram.png`: UML class diagram

## Requirement map

| Req. | Where |
|---|---|
| R1 Encapsulation | All fields in all classes are private. Validation is in the setters, and the constructors call them: `model/Membership.java` (`setMemberName()`, `setAge()`), `model/UnlimitedMembership.java` (`setMonths()`), `model/VisitPackMembership.java` (`setVisits()`), `model/Training.java` (`setTitle()`, `setTrainerName()`, `setDurationMinutes()`), `model/PersonalTraining.java` (`setHourlyRate()`), `model/GroupTraining.java` (`setPricePerPerson()`, `setParticipants()`) |
| R2 Inheritance and abstraction | `model/Membership.java` (abstract) with `UnlimitedMembership`, `VisitPackMembership`; `model/Training.java` (abstract) with `PersonalTraining`, `GroupTraining`. Every subclass constructor calls `super(...)` |
| R3 Polymorphism | `view/MembershipTab.java`, method `updateTotal()`: loop over `List<Membership>`, calls `calculatePrice()`. `view/TrainingTab.java`, method `updateTotal()`: loop over `List<Training>`, calls `calculateCost()` |
| R4 Interface | `model/Billable.java`, implemented by `Membership` and `Training`; used in `view/GymApp.java`, method `dataChanged()` |
| R5 Collections and generics | `model/DataStore.java`: `ArrayList` fields `memberships`, `trainings`, `observers` |
| R6 Exceptions | `model/InvalidMembershipException.java`: thrown in the setters of the Membership classes, caught in `view/MembershipTab.java`, `onAdd()`. `model/InvalidTrainingException.java`: thrown in the setters of the Training classes, caught in `view/TrainingTab.java`, `onAdd()`. Both are shown in an Alert by `showError()` |
| R7 File I/O | `model/FileManager.java` (`saveMemberships()`, `saveTrainings()`, `loadMemberships()`, `loadTrainings()`), called from `save()` and `load()` in `model/DataStore.java`. A missing file is handled in `readLines()` |
| R8 JavaFX GUI | `view/GymApp.java`, `start()`: TabPane. `view/MembershipTab.java` and `view/TrainingTab.java`: form (`createForm()`), TableView (`createTable()`), Add and Delete buttons with lambda handlers |
| R9 MVC | `model` package has no javafx imports; GUI classes are in the `view` package |
| R10 Singleton and Observer | Singleton: `model/DataStore.java`, private constructor and `getInstance()`. Observer: `model/DataObserver.java`, `notifyObservers()` in `DataStore`; observers are registered in `view/GymApp.java`, `start()`, and updated in the `dataChanged()` methods |
| R11 UML class diagram | `uml-class-diagram.png` |
