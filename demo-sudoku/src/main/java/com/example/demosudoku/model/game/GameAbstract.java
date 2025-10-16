package com.example.demosudoku.model.game;

import com.example.demosudoku.model.board.Board;
import javafx.scene.control.TextField;

import javafx.scene.layout.GridPane;


import java.util.ArrayList;


/**
 * Base abstracta con utilidades comunes para el juego.
 */
public abstract class GameAbstract implements IGame {
    /** Grid de la UI. */
    protected final GridPane boardGridpane;
    /** Estado del tablero. */
    protected final Board board;
    /** Referencias a las celdas creadas. */
    protected final ArrayList<TextField> numberFields;
      @Override
    public abstract void darAyuda();

    @Override
    public abstract void reset();

    public GameAbstract(GridPane boardGridpane) {
        this.boardGridpane = boardGridpane;
        this.board = new Board();
        this.numberFields = new ArrayList<>();
    }

    /** Cada implementación debe crear/arrancar el juego. */
    @Override
    public abstract void startGame();

    /* ===================== Helpers comunes ===================== */


    /** Snapshot del grid actual (0 = vacío). */
    protected int[][] snapshotGrid() {
        int[][] g = new int[6][6];
        for (javafx.scene.Node node : boardGridpane.getChildren()) {
            if (!(node instanceof TextField tf)) continue;
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (r == null) r = 0;
            if (c == null) c = 0;
            String s = tf.getText() == null ? "" : tf.getText().trim();
            g[r][c] = s.isEmpty() ? 0 : Integer.parseInt(s);
        }
        return g;
    }

    /** Obtiene la celda (TextField) en (fila,col). */
    protected TextField getCell(int fila, int col) {
        for (javafx.scene.Node node : boardGridpane.getChildren()) {
            Integer f = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (f == null) f = 0;
            if (c == null) c = 0;
            if (f == fila && c == col && node instanceof TextField txt) return txt;
        }
        return null;
    }
}

