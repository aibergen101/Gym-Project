package view;

import java.util.Comparator;
import java.util.Locale;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.DataObserver;
import model.DataStore;
import model.GroupTraining;
import model.InvalidTrainingException;
import model.PersonalTraining;
import model.Training;

/**
 * GUI of module 2: form, table and buttons for trainings.
 *
 * @author TODO_NAME_SURNAME
 */
public class TrainingTab extends Tab implements DataObserver {

    private static final String PERSONAL = "Personal";
    private static final String GROUP = "Group";

    private final DataStore store = DataStore.getInstance();
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField titleField = new TextField();
    private final TextField trainerField = new TextField();
    private final TextField durationField = new TextField();
    private final Label priceLabel = new Label("Hourly rate:");
    private final TextField priceField = new TextField();
    private final TextField participantsField = new TextField();
    private final TableView<Training> table = new TableView<>();
    private final Label totalLabel = new Label();

    public TrainingTab() {
        setText("Trainings");
        setClosable(false);
        createTable();

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> onAdd());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(event -> onDelete());
        HBox buttons = new HBox(10, addButton, deleteButton);

        VBox content = new VBox(10, createForm(), buttons, table, totalLabel);
        content.setPadding(new Insets(10));
        setContent(content);
    }

    private GridPane createForm() {
        typeBox.getItems().addAll(PERSONAL, GROUP);
        typeBox.setValue(PERSONAL);
        typeBox.setOnAction(event -> onTypeChanged());
        participantsField.setDisable(true); // used only for group trainings

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Type:"), typeBox);
        form.addRow(1, new Label("Title:"), titleField, new Label("Trainer name:"), trainerField);
        form.addRow(2, new Label("Duration (min):"), durationField, priceLabel, priceField);
        form.addRow(3, new Label("Participants:"), participantsField);
        return form;
    }

    private void createTable() {
        TableColumn<Training, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getType()));

        TableColumn<Training, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getTitle()));
        titleColumn.setPrefWidth(160);

        TableColumn<Training, String> trainerColumn = new TableColumn<>("Trainer name");
        trainerColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getTrainerName()));
        trainerColumn.setPrefWidth(150);

        TableColumn<Training, Integer> durationColumn = new TableColumn<>("Minutes");
        durationColumn.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getDurationMinutes()));

        TableColumn<Training, String> detailsColumn = new TableColumn<>("Details");
        detailsColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getDetails()));
        detailsColumn.setPrefWidth(170);

        TableColumn<Training, String> costColumn = new TableColumn<>("Cost");
        costColumn.setCellValueFactory(row -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", row.getValue().calculateCost())));
        // the cells contain text, so tell the table to sort them as numbers
        costColumn.setComparator(Comparator.comparingDouble(text -> Double.parseDouble(text)));

        table.getColumns().add(typeColumn);
        table.getColumns().add(titleColumn);
        table.getColumns().add(trainerColumn);
        table.getColumns().add(durationColumn);
        table.getColumns().add(detailsColumn);
        table.getColumns().add(costColumn);
    }

    private boolean isPersonal() {
        return typeBox.getValue().equals(PERSONAL);
    }

    private void onTypeChanged() {
        priceLabel.setText(isPersonal() ? "Hourly rate:" : "Price per person:");
        participantsField.setDisable(isPersonal());
    }

    private void onAdd() {
        try {
            String title = titleField.getText();
            String trainer = trainerField.getText();
            int duration = Integer.parseInt(durationField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            Training training;
            if (isPersonal()) {
                training = new PersonalTraining(title, trainer, duration, price);
            } else {
                int participants = Integer.parseInt(participantsField.getText().trim());
                training = new GroupTraining(title, trainer, duration, price, participants);
            }
            store.addTraining(training);

            titleField.clear();
            trainerField.clear();
            durationField.clear();
            priceField.clear();
            participantsField.clear();
        } catch (NumberFormatException e) {
            showError("Duration, price and participants must be numbers (for example 60, 12.5 and 8).");
        } catch (InvalidTrainingException e) {
            showError(e.getMessage());
        }
    }

    private void onDelete() {
        Training selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a training in the table first.");
            return;
        }
        store.removeTraining(selected);
    }

    /** Called by the DataStore (Observer). */
    @Override
    public void dataChanged() {
        table.getItems().setAll(store.getTrainings());
        updateTotal();
    }

    /** Polymorphism: each object uses its own calculateCost(). */
    private void updateTotal() {
        double total = 0;
        for (Training training : store.getTrainings()) {
            total += training.calculateCost();
        }
        totalLabel.setText(String.format(Locale.US, "Total training cost: %.2f", total));
    }

    private void showError(String message) {
        new Alert(AlertType.ERROR, message).showAndWait();
    }
}
