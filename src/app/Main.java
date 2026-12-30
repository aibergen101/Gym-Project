package app;

import javafx.application.Application;
import view.MainWindow;

/**
 * Starting point of the program. It does not extend Application, because then
 * Java would ask for the JavaFX VM arguments.
 *
 * @author Nurmukhammed Zholymbek
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(MainWindow.class, args);
    }
}
