package view;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Message windows that are used in all tabs.
 *
 * @author Nurmukhammed Zholymbek
 */
public class Dialogs {

    private Dialogs() {
    }

    public static void showError(String message) {
        show(AlertType.ERROR, message);
    }

    public static void showInfo(String message) {
        show(AlertType.INFORMATION, message);
    }

    private static void show(AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
