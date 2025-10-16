package com.example.demosudoku.controller;

import com.example.demosudoku.model.user.User;
import com.example.demosudoku.utils.AlertBox;
import com.example.demosudoku.view.SudokuGameStage;
import com.example.demosudoku.view.SudokuWelcomeStage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controller for the welcome screen (sudoku-welcome-view.fxml).
 * It handles user interaction for starting a new game.
 */
public class SudokuWelcomeController {

    /**
     * The TextField where the user enters their nickname.
     */
    @FXML
    private TextField nicknameTxt;

    /**
     * Handles the "Play" button action. It validates the user's nickname,
     * creates a new User, passes it to the game controller, and transitions
     * from the welcome stage to the game stage.
     *
     * @param event The action event triggered by clicking the button.
     * @throws IOException If the SudokuGameStage FXML file cannot be loaded.
     */
    @FXML
    void handlePlay(ActionEvent event) throws IOException {
        String nickname = nicknameTxt.getText().trim();

        if (!nickname.isEmpty()) {
            // Create user
            User user = new User(nickname);

            // open game window
            SudokuGameStage gameStage = SudokuGameStage.getInstance();
            gameStage.getController().setUser(user);

            // Cerrar pantalla de bienvenida
            SudokuWelcomeStage.deleteInstance();

            // show game
            gameStage.show();
        } else {
            new AlertBox().showAlert("Error", "Ingresa un nickname", Alert.AlertType.ERROR);
        }
    }
}
