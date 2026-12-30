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
import model.DataListener;
import model.DataStore;
import model.GraduateStudent;
import model.InvalidStudentException;
import model.Student;
import model.UndergraduateStudent;

/**
 * Tab of the Student module.
 *
 * @author Nurmukhammed Zholymbek
 */
public class StudentTab extends Tab implements DataListener {

    private static final String UNDERGRADUATE = "Undergraduate";
    private static final String GRADUATE = "Graduate";

    private final DataStore store = DataStore.getInstance();

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField numberField = new TextField();
    private final TextField nameField = new TextField();
    private final Label extraLabel = new Label("GPA");
    private final TextField extraField = new TextField();
    private final TableView<Student> table = new TableView<>();
    private final Label totalLabel = new Label();

    public StudentTab() {
        super("Students");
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
        typeBox.getItems().addAll(UNDERGRADUATE, GRADUATE);
        typeBox.setValue(UNDERGRADUATE);
        typeBox.setOnAction(event -> onTypeChanged());

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> onAdd());
        Button deleteButton = new Button("Delete selected");
        deleteButton.setOnAction(event -> onDelete());

        VBox form = new VBox(6, new Label("Type"), typeBox,
                new Label("Student number"), numberField,
                new Label("Full name"), nameField,
                extraLabel, extraField,
                addButton, deleteButton);
        form.setPadding(new Insets(0, 15, 0, 0));
        form.setPrefWidth(230);
        return form;
    }

    private void createColumns() {
        TableColumn<Student, String> numberColumn = new TableColumn<>("Number");
        numberColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getStudentNo()));

        TableColumn<Student, String> nameColumn = new TableColumn<>("Full name");
        nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getFullName()));
        nameColumn.setPrefWidth(200);

        TableColumn<Student, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getType()));
        typeColumn.setPrefWidth(120);

        TableColumn<Student, Integer> limitColumn = new TableColumn<>("Credit limit");
        limitColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getCreditLimit()));
        limitColumn.setPrefWidth(100);

        table.getColumns().addAll(List.of(numberColumn, nameColumn, typeColumn, limitColumn));
    }

    private void onTypeChanged() {
        if (typeBox.getValue().equals(UNDERGRADUATE)) {
            extraLabel.setText("GPA");
        } else {
            extraLabel.setText("Assistant hours per week");
        }
    }

    private void onAdd() {
        try {
            String number = numberField.getText();
            String name = nameField.getText();
            String extra = extraField.getText().trim();

            if (typeBox.getValue().equals(UNDERGRADUATE)) {
                store.addStudent(new UndergraduateStudent(number, name, Double.parseDouble(extra)));
            } else {
                store.addStudent(new GraduateStudent(number, name, Integer.parseInt(extra)));
            }
            numberField.clear();
            nameField.clear();
            extraField.clear();
        } catch (NumberFormatException e) {
            Dialogs.showError(extraLabel.getText() + " must be a number.");
        } catch (InvalidStudentException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    private void onDelete() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.showError("Select a student in the table.");
            return;
        }
        try {
            store.deleteStudent(selected);
        } catch (InvalidStudentException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    @Override
    public void onDataChanged() {
        table.getItems().setAll(store.getStudents());
        updateTotal();
    }

    private void updateTotal() {
        int total = 0;
        for (Student student : store.getStudents()) {
            total += student.getCreditLimit();
        }
        totalLabel.setText("Total credit limit of all students: " + total);
    }
}
