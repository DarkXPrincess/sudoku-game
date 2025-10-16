package com.example.demosudoku.model.game;

import com.example.demosudoku.utils.Solver;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * Game logic + UI wiring for the 6x6 Sudoku.
 * - Validates per-cell (row/col/block) and colors only the offending cell.
 * - Draws thick borders between 2x3 subgrids (done per TextField style).
 * - Provides unlimited "Help" that fills a single correct value.
 * - When the board is fully and correctly completed, regenerates a new puzzle
 *   with different givens and positions.
 */
public class Game extends GameAbstract implements IGame {

    /** Devuelve una lista de celdas {r,c} que están en conflicto con la regla de Sudoku. */
private java.util.List<int[]> findConflicts() {
    int[][] g = snapshotGrid();
    java.util.List<int[]> out = new java.util.ArrayList<>();
    for (int r = 0; r < 6; r++) {
        for (int c = 0; c < 6; c++) {
            int v = g[r][c];
            if (v == 0) continue;
            if (!isConsistentIgnoringSelf(g, r, c, v)) {
                out.add(new int[]{r, c});
            }
        }
    }
    return out;
}

/** Comprueba si (r,c)=v no se repite en su fila/columna/bloque 2×3 (ignorando la propia celda). */
private boolean isConsistentIgnoringSelf(int[][] g, int r, int c, int v) {
    // fila
    for (int j = 0; j < 6; j++) if (j != c && g[r][j] == v) return false;
    // columna
    for (int i = 0; i < 6; i++) if (i != r && g[i][c] == v) return false;
    // bloque 2×3
    int sr = (r / 2) * 2, sc = (c / 3) * 3;
    for (int i = 0; i < 2; i++)
        for (int j = 0; j < 3; j++) {
            int rr = sr + i, cc = sc + j;
            if ((rr != r || cc != c) && g[rr][cc] == v) return false;
        }
    return true;
}

    /* ---------- visual styles ---------- */
    // Do NOT set border-width here; we preserve the base grid borders.
    private static final String ERROR_STYLE = "-fx-background-color:#ffebee; -fx-border-color:#d32f2f;";
    private static final String HINT_STYLE  = "-fx-background-color:#FFF9C4;";

    // Base grid (kept in each cell)
    private static final int THIN = 1;
    private static final int THICK = 3;
    private static final String LINE_COLOR = "#263238";
    private static final String CELL_BG    = "white";

    private final com.example.demosudoku.utils.IAlertBox alerts;

    private TextField lastHintCell = null;

    public Game(GridPane boardGridpane, com.example.demosudoku.utils.IAlertBox alerts) {
        super(boardGridpane);
        this.alerts = alerts;
    }

    /* ======================== Grid drawing helpers ======================== */

    /** Builds the base CSS (borders + bg) for cell (row,col) with 2x3 block dividers. */
    private String baseBorderStyle(int row, int col) {
        // thick horizontal lines before rows 0,2,4; thick vertical before cols 0,3
        int top    = (row == 0 || row % 2 == 0) ? THICK : THIN; // 0,2,4
        int left   = (col == 0 || col % 3 == 0) ? THICK : THIN; // 0,3
        int right  = (col == 5) ? THICK : THIN;                 // outer border
        int bottom = (row == 5) ? THICK : THIN;                 // outer border

        return "-fx-background-color:" + CELL_BG + ";"
             + "-fx-border-color:" + LINE_COLOR + " " + LINE_COLOR + " " + LINE_COLOR + " " + LINE_COLOR + ";"
             + "-fx-border-width:" + top + " " + right + " " + bottom + " " + left + ";";
    }

    /** Applies and stores the base style for later restoration. */
    private void applyBaseBorder(TextField tf, int row, int col) {
        String base = baseBorderStyle(row, col);
        tf.setStyle(base);
        tf.getProperties().put("baseStyle", base);
    }

    /** Returns the stored base style, or empty string if missing. */
    private String getBaseStyle(TextField tf) {
        Object v = tf.getProperties().get("baseStyle");
        return (v instanceof String) ? (String) v : "";
    }

    /* ============================ Game wiring ============================= */

    @Override
    public void startGame() {
        // Create 36 cells, style them, and place givens
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 6; c++) {

                TextField txt = new TextField();
                txt.setAlignment(Pos.CENTER);

                // let each TextField fill its grid cell
                txt.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                GridPane.setHgrow(txt, Priority.ALWAYS);
                GridPane.setVgrow(txt, Priority.ALWAYS);

                // base borders (thick between 2x3 blocks)
                applyBaseBorder(txt, r, c);

                int number = board.getBoard().get(r).get(c);
                if (number != 0) {
                    txt.setText(String.valueOf(number));
                    txt.setEditable(false);
                } else {
                    txt.setText("");
                    txt.setEditable(true);
                }

                handleNumberField(txt, r, c);
                boardGridpane.add(txt, c, r);
            }
        }
    }

    /** Key handler per cell: validates input and checks for completion. */
    private void handleNumberField(TextField txt, int row, int col) {
        txt.setOnKeyReleased(e -> {
            String input = txt.getText() == null ? "" : txt.getText().trim();

            // allow only [1-6] or empty
            if (!input.matches("[1-6]?")) {
                txt.setText("");
                txt.setStyle(getBaseStyle(txt));
                return;
            }

            // if the user edits the last hinted cell, remove the hint highlight
            if (lastHintCell == txt) {
                lastHintCell.setStyle(getBaseStyle(lastHintCell));
                lastHintCell = null;
            }

            if (input.isEmpty()) {
                txt.setStyle(getBaseStyle(txt));
            } else {
                int val = Integer.parseInt(input);
                boolean ok = validador.isValidMove(boardGridpane, row, col, val);
                txt.setStyle(ok ? getBaseStyle(txt) : getBaseStyle(txt) + ERROR_STYLE);
            }

            // If the whole board is valid and full -> regenerate a new puzzle
            try {
                if (validador.tableroCompletoYValido(boardGridpane)) {
                    reset();
                }
            } catch (Exception ignored) { }
        });
    }

    /* ============================== Hints ================================= */

    /** Called by the Help button: fills one correct value and highlights it. */
    @Override
    public void darAyuda() {

    // 0) restablece estilos base (sin borrar un posible highlight de ayuda correcta)
    for (javafx.scene.Node node : boardGridpane.getChildren()) {
        if (node instanceof TextField tf) {
            // si era la última ayuda, mantén el fondo amarillo; si no, base
            if (tf != lastHintCell) tf.setStyle(getBaseStyle(tf));
        }
    }

    // 1) detectar celdas en conflicto y marcarlas en rojo
    java.util.List<int[]> conflicts = findConflicts();
    if (!conflicts.isEmpty()) {
        for (int[] rc : conflicts) {
            TextField tf = getCelda(rc[0], rc[1]);
            if (tf != null) tf.setStyle(getBaseStyle(tf) + ERROR_STYLE);
        }
        mostrarMensaje("Help",
            "There are conflicts on the board. Fix the red cells (duplicate in row, column or block) and try help again.");
        return;
    }

    // 2) tomar estado actual y resolver
    int[][] state  = snapshotGrid();       // 0 = vacío
    int[][] solved = deepCopy(state);
    if (!Solver.solve(solved)) {
        // Tablero consistente pero sin solución (muy raro). Avisar.
        mostrarMensaje("Help",
            "No valid candidates from the current state. Please check again.");
        return;
    }

    // 3) elegir una celda vacía y sugerir su valor correcto
    int r = -1, c = -1;
    outer:
    for (int i = 0; i < 6; i++) {
        for (int j = 0; j < 6; j++) {
            if (state[i][j] == 0) { r = i; c = j; break outer; }
        }
    }
    if (r == -1) {
        mostrarMensaje("Help", "There are no empty cells.");
        return;
    }

    TextField celda = getCelda(r, c);
    if (celda == null) return;

    if (lastHintCell != null && lastHintCell != celda) {
        lastHintCell.setStyle(getBaseStyle(lastHintCell));
    }
    celda.setText(String.valueOf(solved[r][c]));
    celda.setStyle(getBaseStyle(celda) + HINT_STYLE);
    lastHintCell = celda;

    }

    /* ============================== Reset ================================= */

    /** Public reset (exposed via IGame). */
    @Override
    public void reset() {
        resetPuzzleWithNewGivens();
    }

    private void resetPuzzleWithNewGivens() {
        // 1) regenerate new puzzle (new givens/positions)
        board.regenerate();

        // 2) apply to existing TextFields
        applyBoardToUI();

        // 3) feedback
        mostrarMensaje("New puzzle",
                "Congratulations, you solved it!\nA new puzzle was generated with random givens.");
    }

    /** Re-applies board state to already created TextFields. */
    private void applyBoardToUI() {
        if (lastHintCell != null) {
            lastHintCell.setStyle(getBaseStyle(lastHintCell));
            lastHintCell = null;
        }

        for (javafx.scene.Node node : boardGridpane.getChildren()) {
            if (!(node instanceof TextField txt)) continue;

            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (r == null) r = 0;
            if (c == null) c = 0;

            // recompute and store base style (in case size/layout changed)
            applyBaseBorder(txt, r, c);

            int value = board.getBoard().get(r).get(c);
            if (value != 0) {
                txt.setText(String.valueOf(value));
                txt.setEditable(false);
            } else {
                txt.setText("");
                txt.setEditable(true);
            }
        }
    }

    /* ============================ Utilities =============================== */

    /** Snapshot current UI -> 6x6 matrix (0 for empty). */
    @Override
    protected int[][] snapshotGrid() {
        int[][] g = new int[6][6];
        for (javafx.scene.Node node : boardGridpane.getChildren()) {
            if (!(node instanceof TextField tf)) continue;
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (r == null || c == null || r > 5 || c > 5) continue; // skip bottom buttons row etc.
            String s = tf.getText() == null ? "" : tf.getText().trim();
            g[r][c] = s.isEmpty() ? 0 : Integer.parseInt(s);
        }
        return g;
    }

    private static int[][] deepCopy(int[][] g) {
        int[][] c = new int[g.length][g[0].length];
        for (int i = 0; i < g.length; i++) System.arraycopy(g[i], 0, c[i], 0, g[i].length);
        return c;
    }

    /** Returns the TextField at (row,col). */
    private TextField getCelda(int row, int col) {
        for (javafx.scene.Node node : boardGridpane.getChildren()) {
            if (!(node instanceof TextField tf)) continue;
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (r == null) r = 0;
            if (c == null) c = 0;
            if (r == row && c == col) return tf;
        }
        return null;
    }

    private void mostrarMensaje(String header, String content) {
        alerts.showAlert(header, content, Alert.AlertType.INFORMATION);
    }
}
