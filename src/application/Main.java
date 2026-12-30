package application;

import javafx.application.Application;
import view.GymApp;

/**
 * Starts the program. This class does not extend Application on purpose:
 * this way Eclipse can run it without extra JavaFX VM arguments.
 *
 * @author TODO_NAME_SURNAME
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(GymApp.class, args);
    }
}
