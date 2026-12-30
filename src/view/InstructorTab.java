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
import model.DataListener;
import model.DataStore;
import model.FullTimeInstructor;
import model.Instructor;
import model.InvalidInstructorException;
import model.PartTimeInstructor;

/**
 * Tab of the Instructor module.
 *
 * @author Nurmukhammed Zholymbek
 */
public class InstructorTab extends Tab implements DataListener {

    private static final String FULL_TIME = "Full-time";
    private static final String PART_TIME = "Part-time";

    private final DataStore store = DataStore.getInstance();

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField numberField = new TextField();
    private final TextField nameField = new TextField();
    private final Label moneyLabel = new Label("Base salary");
    private final TextField moneyField = new TextField();
    private final Label timeLabel = new Label("Years of work");
    private final TextField timeField = new TextField();
    private final TableView<Instructor> table = new TableView<>();
    private final Label totalLabel = new Label();

    public InstructorTab() {
        super("Instructors");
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
        typeBox.getItems().addAll(FULL_TIME, PART_TIME);
        typeBox.setValue(FULL_TIME);
        typeBox.setOnAction(event -> onTypeChanged());

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> onAdd());
        Button deleteButton = new Button("Delete selected");
        deleteButton.setOnAction(event -> onDelete());

        VBox form = new VBox(6, new Label("Type"), typeBox,
                new Label("Staff number"), numberField,
                new Label("Full name"), nameField,
                moneyLabel, moneyField,
                timeLabel, timeField,
                addButton, deleteButton);
        form.setPadding(new Insets(0, 15, 0, 0));
        form.setPrefWidth(230);
        return form;
    }

    private void createColumns() {
        TableColumn<Instructor, Integer> numberColumn = new TableColumn<>("Number");
        numberColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getStaffNo()));

        TableColumn<Instructor, String> nameColumn = new TableColumn<>("Full name");
        nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getFullName()));
        nameColumn.setPrefWidth(200);

        TableColumn<Instructor, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getType()));
        typeColumn.setPrefWidth(120);

        TableColumn<Instructor, Double> salaryColumn = new TableColumn<>("Monthly salary");
        salaryColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().calculateSalary()));
        salaryColumn.setPrefWidth(120);

        table.getColumns().addAll(List.of(numberColumn, nameColumn, typeColumn, salaryColumn));
    }

    private void onTypeChanged() {
        if (typeBox.getValue().equals(FULL_TIME)) {
            moneyLabel.setText("Base salary");
            timeLabel.setText("Years of work");
        } else {
            moneyLabel.setText("Hourly rate");
            timeLabel.setText("Hours per week");
        }
    }

    private void onAdd() {
        try {
            int number = Integer.parseInt(numberField.getText().trim());
            String name = nameField.getText();
            int money = Integer.parseInt(moneyField.getText().trim());
            int time = Integer.parseInt(timeField.getText().trim());

            if (typeBox.getValue().equals(FULL_TIME)) {
                store.addInstructor(new FullTimeInstructor(number, name, money, time));
            } else {
                store.addInstructor(new PartTimeInstructor(number, name, money, time));
            }
            numberField.clear();
            nameField.clear();
            moneyField.clear();
            timeField.clear();
        } catch (NumberFormatException e) {
            Dialogs.showError("Staff number, " + moneyLabel.getText().toLowerCase() + " and "
                    + timeLabel.getText().toLowerCase() + " must be whole numbers.");
        } catch (InvalidInstructorException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    private void onDelete() {
        Instructor selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.showError("Select an instructor in the table.");
            return;
        }
        try {
            store.deleteInstructor(selected);
        } catch (InvalidInstructorException e) {
            Dialogs.showError(e.getMessage());
        }
    }

    @Override
    public void onDataChanged() {
        table.getItems().setAll(store.getInstructors());
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (Instructor instructor : store.getInstructors()) {
            total += instructor.calculateSalary();
        }
        totalLabel.setText(String.format(Locale.US, "Total monthly salaries: %.2f", total));
    }
}
