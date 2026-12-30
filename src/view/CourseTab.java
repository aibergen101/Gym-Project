package view;

import java.util.List;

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
import model.Instructor;
import model.InvalidCourseException;
import model.LabCourse;
import model.LectureCourse;

/**
 * Tab of the Course module.
 *
 * @author Nurmukhammed Zholymbek
 */
public class CourseTab extends Tab implements DataListener {

    private static final String LECTURE = "Lecture";
    private static final String LAB = "Lab";

    private final DataStore store = DataStore.getInstance();

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField codeField = new TextField();
    private final TextField titleField = new TextField();
    private final TextField creditsField = new TextField();
    private final ComboBox<Instructor> instructorBox = new ComboBox<>();
    private final Label placesLabel = new Label("Room seats");
    private final TextField placesField = new TextField();
    private final TableView<Course> table = new TableView<>();
    private final Label totalLabel = new Label();

    public CourseTab() {
        super("Courses");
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
        typeBox.getItems().addAll(LECTURE, LAB);
        typeBox.setValue(LECTURE);
        typeBox.setOnAction(event -> onTypeChanged());

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> onAdd());
        Button deleteButton = new Button("Delete selected");
        deleteButton.setOnAction(event -> onDelete());

        VBox form = new VBox(6, new Label("Type"), typeBox,
                new Label("Code"), codeField,
                new Label("Title"), titleField,
                new Label("Credits"), creditsField,
                new Label("Instructor"), instructorBox,
                placesLabel, placesField,
                addButton, deleteButton);
        form.setPadding(new Insets(0, 15, 0, 0));
        form.setPrefWidth(230);
        return form;
    }

    private void createColumns() {
        TableColumn<Course, String> codeColumn = new TableColumn<>("Code");
        codeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getCode()));

        TableColumn<Course, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getTitle()));
        titleColumn.setPrefWidth(210);

        TableColumn<Course, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getType()));

        TableColumn<Course, Integer> creditsColumn = new TableColumn<>("Credits");
        creditsColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getCredits()));

        TableColumn<Course, String> instructorColumn = new TableColumn<>("Instructor");
        instructorColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().getInstructor().getFullName()));
        instructorColumn.setPrefWidth(150);

        TableColumn<Course, Integer> capacityColumn = new TableColumn<>("Capacity");
        capacityColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getCapacity()));

        table.getColumns().addAll(List.of(codeColumn, titleColumn, typeColumn, creditsColumn,
                instructorColumn, capacityColumn));
    }

    private void onTypeChanged() {
        if (typeBox.getValue().equals(LECTURE)) {
            placesLabel.setText("Room seats");
        } else {
            placesLabel.setText("Computers");
        }
    }

    private void onAdd() {
        try {
            String code = codeField.getText();
            String title = titleField.getText();
            int credits = Integer.parseInt(creditsField.getText().trim());
            Instructor instructor = instructorBox.getValue();
            int places = Integer.parseInt(placesField.getText().trim());

            if (typeBox.getValue().equals(LECTURE)) {
                store.addCourse(new LectureCourse(code, title, credits, instructor, places));
            } else {
                store.addCourse(new LabCourse(code, title, credits, instructor, places));
            }
            codeField.clear();
            titleField.clear();
            creditsField.clear();
            placesField.clear();
        } catch (NumberFormatException e) {
            Dialogs.showError("Credits and " + placesLabel.getText().toLowerCase() + " must be whole numbers.");
        } catch (InvalidCourseException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    private void onDelete() {
        Course selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.showError("Select a course in the table.");
            return;
        }
        try {
            store.deleteCourse(selected);
        } catch (InvalidCourseException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    @Override
    public void onDataChanged() {
        table.getItems().setAll(store.getCourses());
        updateInstructorBox();
        updateTotal();
    }

    /** Fills the list again and keeps the selected instructor if it was not deleted. */
    private void updateInstructorBox() {
        Instructor selected = instructorBox.getValue();
        List<Instructor> instructors = store.getInstructors();
        instructorBox.getItems().setAll(instructors);
        instructorBox.setValue(instructors.contains(selected) ? selected : null);
    }

    private void updateTotal() {
        int total = 0;
        for (Course course : store.getCourses()) {
            total += course.getCapacity();
        }
        totalLabel.setText("Total capacity of all courses: " + total);
    }
}
