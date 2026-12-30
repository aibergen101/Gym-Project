package view;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.Billable;
import model.DataObserver;
import model.DataStore;

/**
 * Main window: a TabPane with one tab per module, the Save button and the
 * total income of both modules.
 *
 * @author TODO_NAME_SURNAME
 */
public class GymApp extends Application implements DataObserver {

    private final DataStore store = DataStore.getInstance();
    private final Label incomeLabel = new Label();

    @Override
    public void start(Stage stage) {
        MembershipTab membershipTab = new MembershipTab();
        TrainingTab trainingTab = new TrainingTab();
        TabPane tabPane = new TabPane(membershipTab, trainingTab);

        // Observer connection: the store notifies these objects after every change
        store.addObserver(membershipTab);
        store.addObserver(trainingTab);
        store.addObserver(this);

        Button saveButton = new Button("Save");
        saveButton.setOnAction(event -> onSave());
        HBox bottom = new HBox(15, saveButton, incomeLabel);
        bottom.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(tabPane);
        root.setBottom(bottom);

        stage.setTitle("Gym");
        stage.setScene(new Scene(root, 800, 550));
        stage.setOnCloseRequest(event -> onClose(event));
        stage.show();

        List<String> problems = store.load();
        if (!problems.isEmpty()) {
            new Alert(AlertType.WARNING, "Some data was not loaded and will be lost after the next save:\n"
                    + String.join("\n", problems)).showAndWait();
        }
    }

    /** Uses the Billable interface: one loop for the objects of both modules. */
    @Override
    public void dataChanged() {
        double total = 0;
        for (Billable billable : store.getBillables()) {
            total += billable.getAmount();
        }
        incomeLabel.setText(String.format(Locale.US, "Total income (memberships + trainings): %.2f", total));
    }

    private void onSave() {
        try {
            store.save();
            new Alert(AlertType.INFORMATION, "All data is saved.").showAndWait();
        } catch (IOException e) {
            new Alert(AlertType.ERROR, "Cannot save the data: " + e.getMessage()).showAndWait();
        }
    }

    /** Saves the changes before the window closes. */
    private void onClose(WindowEvent event) {
        if (!store.isChanged()) {
            return;
        }
        try {
            store.save();
        } catch (IOException e) {
            Alert alert = new Alert(AlertType.CONFIRMATION,
                    "Cannot save the data: " + e.getMessage() + "\nClose without saving?");
            if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                event.consume(); // keep the window open
            }
        }
    }
}
