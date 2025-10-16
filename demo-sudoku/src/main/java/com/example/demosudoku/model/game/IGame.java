package com.example.demosudoku.model.game;

/**
 * Defines the contract for a game class. Any class that implements
 * this interface must provide a method to start the game.
 */
public interface IGame {
    /**
     * Initializes and starts the game logic.
     */
    void startGame();
    /** Proporciona una ayuda (sugerencia válida) al jugador. */
    void darAyuda();

    /** Reinicia el puzzle con nuevos números/posiciones iniciales. */
    void reset();
}
