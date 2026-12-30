package view;

import java.io.IOException;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import model.DataStore;
import model.FileStorage;

/**
 * Main window with one tab for each module.
 *
 * @author Nurmukhammed Zholymbek
 */
public class MainWindow extends Application {

    private final DataStore store = DataStore.getInstance();
    private final FileStorage storage = new FileStorage();

    @Override
    public void start(Stage stage) {
        StudentTab studentTab = new StudentTab();
        InstructorTab instructorTab = new InstructorTab();
        CourseTab courseTab = new CourseTab();
        RegistrationTab registrationTab = new RegistrationTab();

        // every tab listens to the store and updates its table
        store.addListener(studentTab);
        store.addListener(instructorTab);
        store.addListener(courseTab);
        store.addListener(registrationTab);

        Button saveButton = new Button("Save all");
        saveButton.setOnAction(event -> {
            if (save()) {
                Dialogs.showInfo("All data is saved.");
            }
        });

        BorderPane root = new BorderPane();
        root.setTop(new ToolBar(saveButton));
        root.setCenter(new TabPane(studentTab, instructorTab, courseTab, registrationTab));
        BorderPane.setMargin(root.getCenter(), new Insets(5));

        stage.setTitle("Course Registration");
        stage.setScene(new Scene(root, 950, 560));
        stage.setOnCloseRequest(event -> onClose(event));
        stage.show();

        List<String> errors = storage.load();
        if (!errors.isEmpty()) {
            Dialogs.showError("These lines were skipped. They will be lost after the next save.\n\n"
                    + String.join("\n", errors));
        }
    }

    /** Returns false if the files cannot be written. */
    private boolean save() {
        try {
            storage.save();
            return true;
        } catch (IOException e) {
            Dialogs.showError("The data cannot be saved: " + e.getMessage());
            return false;
        }
    }

    /** Asks about unsaved changes. event.consume() keeps the window open. */
    private void onClose(WindowEvent event) {
        if (!store.isUnsaved()) {
            return;
        }
        Alert alert = new Alert(AlertType.CONFIRMATION, "Save the changes before closing?",
                ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
        alert.setHeaderText(null);
        ButtonType answer = alert.showAndWait().orElse(ButtonType.CANCEL);

        if (answer == ButtonType.CANCEL) {
            event.consume();
        } else if (answer == ButtonType.YES && !save()) {
            event.consume();
        }
    }
}
