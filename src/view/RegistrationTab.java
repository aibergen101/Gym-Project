package view;

import java.util.List;
import java.util.Locale;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import model.Course;
import model.DataListener;
import model.DataStore;
import model.InvalidRegistrationException;
import model.Registration;
import model.RegularRegistration;
import model.RetakeRegistration;
import model.Student;

/**
 * Tab of the Registration module.
 *
 * @author Nurmukhammed Zholymbek
 */
public class RegistrationTab extends Tab implements DataListener {

    private static final String REGULAR = "Regular";
    private static final String RETAKE = "Retake";

    private final DataStore store = DataStore.getInstance();

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final ComboBox<Student> studentBox = new ComboBox<>();
    private final ComboBox<Course> courseBox = new ComboBox<>();
    private final Label extraLabel = new Label("Scholarship (%)");
    private final TextField extraField = new TextField();
    private final TableView<Registration> table = new TableView<>();
    private final Label totalLabel = new Label();

    public RegistrationTab() {
        super("Registrations");
        setClosable(false);
        createColumns();

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(10));
        pane.setLeft(createForm());
        pane.setCenter(table);
        pane.setBottom(totalLabel);
        BorderPane.setMargin(totalLabel, new Insets(10, 0, 0, 0));
        setContent(pane);
        updateTotal();
    }

    private VBox createForm() {
        typeBox.getItems().addAll(REGULAR, RETAKE);
        typeBox.setValue(REGULAR);
        typeBox.setOnAction(event -> onTypeChanged());

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> onAdd());
        Button deleteButton = new Button("Delete selected");
        deleteButton.setOnAction(event -> onDelete());

        VBox form = new VBox(6, new Label("Type"), typeBox,
                new Label("Student"), studentBox,
                new Label("Course"), courseBox,
                extraLabel, extraField,
                addButton, deleteButton);
        form.setPadding(new Insets(0, 15, 0, 0));
        form.setPrefWidth(230);
        return form;
    }

    private void createColumns() {
        TableColumn<Registration, String> numberColumn = new TableColumn<>("Student no.");
        numberColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getStudent().getStudentNo()));
        numberColumn.setPrefWidth(100);

        TableColumn<Registration, String> nameColumn = new TableColumn<>("Student");
        nameColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getStudent().getFullName()));
        nameColumn.setPrefWidth(170);

        TableColumn<Registration, String> courseColumn = new TableColumn<>("Course");
        courseColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getCourse().getCode()));

        TableColumn<Registration, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getType()));

        TableColumn<Registration, Double> feeColumn = new TableColumn<>("Fee");
        feeColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().calculateFee()));

        table.getColumns().addAll(List.of(numberColumn, nameColumn, courseColumn, typeColumn, feeColumn));
    }

    private void onTypeChanged() {
        if (typeBox.getValue().equals(REGULAR)) {
            extraLabel.setText("Scholarship (%)");
        } else {
            extraLabel.setText("Attempt");
        }
    }

    private void onAdd() {
        try {
            Student student = studentBox.getValue();
            Course course = courseBox.getValue();
            int extra = Integer.parseInt(extraField.getText().trim());

            if (typeBox.getValue().equals(REGULAR)) {
                store.addRegistration(new RegularRegistration(student, course, extra));
            } else {
                store.addRegistration(new RetakeRegistration(student, course, extra));
            }
            extraField.clear();
        } catch (NumberFormatException e) {
            Dialogs.showError(extraLabel.getText() + " must be a whole number.");
        } catch (InvalidRegistrationException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    private void onDelete() {
        Registration selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.showError("Select a registration in the table.");
            return;
        }
        store.deleteRegistration(selected);
    }

    @Override
    public void onDataChanged() {
        table.getItems().setAll(store.getRegistrations());
        updateBoxes();
        updateTotal();
    }

    /** Fills both lists again and keeps the selected values if they were not deleted. */
    private void updateBoxes() {
        Student selectedStudent = studentBox.getValue();
        List<Student> students = store.getStudents();
        studentBox.getItems().setAll(students);
        studentBox.setValue(students.contains(selectedStudent) ? selectedStudent : null);

        Course selectedCourse = courseBox.getValue();
        List<Course> courses = store.getCourses();
        courseBox.getItems().setAll(courses);
        courseBox.setValue(courses.contains(selectedCourse) ? selectedCourse : null);
    }

    private void updateTotal() {
        double total = 0;
        for (Registration registration : store.getRegistrations()) {
            total += registration.calculateFee();
        }
        totalLabel.setText(String.format(Locale.US, "Total registration fees: %.2f", total));
    }
}
