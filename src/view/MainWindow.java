package view;

import java.io.IOException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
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
        saveButton.setOnAction(event -> onSave());

        BorderPane root = new BorderPane();
        root.setTop(new ToolBar(saveButton));
        root.setCenter(new TabPane(studentTab, instructorTab, courseTab, registrationTab));
        BorderPane.setMargin(root.getCenter(), new Insets(5));

        stage.setTitle("Course Registration");
        stage.setScene(new Scene(root, 950, 560));
        stage.show();

        storage.load();
    }

    private void onSave() {
        try {
            storage.save();
            Dialogs.showInfo("All data is saved.");
        } catch (IOException e) {
            Dialogs.showError("The data cannot be saved: " + e.getMessage());
        }
    }
}
