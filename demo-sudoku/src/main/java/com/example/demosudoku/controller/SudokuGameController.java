package com.example.demosudoku.controller;

import com.example.demosudoku.model.game.Game;
import com.example.demosudoku.model.game.IGame;
import com.example.demosudoku.model.user.User;
import com.example.demosudoku.utils.AlertBox;
import com.example.demosudoku.utils.IAlertBox;
import com.example.demosudoku.view.SudokuGameStage;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the main Sudoku game view ({@code sudoku-game-view.fxml}).
 * <p>
 * This controller is responsible for:
 * <ul>
 *   <li>Instantiating and starting the game logic.</li>
 *   <li>Binding UI controls (board grid and buttons) to game actions.</li>
 *   <li>Handling lifecycle initialization triggered by the JavaFX loader.</li>
 * </ul>
 */
public class SudokuGameController implements Initializable {

    /**
     * Root grid that contains the 6x6 Sudoku cells.
     * Injected from FXML via {@code fx:id="board"}.
     */
    @FXML
    private GridPane board;

    /**
     * Game façade used by the controller. Program against {@link IGame}
     * to avoid coupling this controller with a specific implementation.
     */
    private IGame game;

    /**
     * Holds the current user profile for the session (set by the welcome flow).
     */
    private User user;

    /** Button that closes the current game window (in FXML: {@code fx:id="salida"}). */
    @FXML
    private Button salida;

    /** Button that triggers in-game hint requests (in FXML: {@code fx:id="helpButton"}). */
    @FXML
    private Button helpButton;

    /**
     * Alert service used to show messages to the player (DI via simple field wiring).
     */
    private final IAlertBox alerts = new AlertBox();

    /**
     * Initializes this controller after its root element has been completely processed.
     * <p>
     * This method:
     * <ol>
     *   <li>Creates a new {@link Game} instance bound to the injected board grid.</li>
     *   <li>Starts the game, rendering the initial puzzle into the UI.</li>
     *   <li>Wires the hint button to invoke {@link IGame#darAyuda()}.</li>
     * </ol>
     *
     * @param url the location used to resolve relative paths for the root object, or {@code null}
     * @param resourceBundle the resources used to localize the root object, or {@code null}
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        game = new Game(board, alerts);
        game.startGame();

        // If the FXML already binds onAction="#handleHelp", remove this line to avoid double wiring.
        helpButton.setOnAction(e -> game.darAyuda());
    }

    /**
     * Injects the current user for this session.
     * Typically called by the welcome controller after the nickname/profile is collected.
     *
     * @param user user profile carrying player metadata (e.g., nickname)
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Handles the "Help" button action from FXML.
     * Delegates to {@link IGame#darAyuda()} to suggest a valid number.
     *
     * @param event the JavaFX action event fired by the button
     */
    @FXML
    private void handleHelp(ActionEvent event) {
        game.darAyuda();
    }

    /**
     * Handles the "Exit" button action from FXML.
     * Closes the current game stage and releases its resources.
     *
     * @param event the JavaFX action event fired by the button
     */
    @FXML
    private void salir(ActionEvent event) {
        SudokuGameStage.deleteInstance();
    }
}
