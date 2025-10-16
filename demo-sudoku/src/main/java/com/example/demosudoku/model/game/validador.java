package com.example.demosudoku.model.game;

import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class validador {

    private static final int N = 6;
    private static final int BLOCK_ROWS = 2;
    private static final int BLOCK_COLS = 3;

    /** Valida solo (row,col)=value contra el estado actual (filas, columnas y bloque 2x3). */
    public static boolean isValidMove(GridPane grid, int row, int col, int value) {
        if (value < 1 || value > N) return false;

        for (Node node : grid.getChildren()) {
            if (!(node instanceof TextField tf)) continue;

            Integer f = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (f == null) f = 0;
            if (c == null) c = 0;

            if (f == row && c == col) continue; // ignorar la propia celda

            String s = tf.getText() == null ? "" : tf.getText().trim();
            if (s.isEmpty()) continue;

            int other;
            try { other = Integer.parseInt(s); } catch (Exception e) { continue; }

            if (other == value) {
                // Fila o columna
                if (f == row || c == col) return false;
                // Bloque 2x3
                if (sameBlock(row, col, f, c)) return false;
            }
        }
        return true;
    }

    /** ¿Tablero completo y válido globalmente? (útil para “¡Ganaste!”). */
    public static boolean tableroCompletoYValido(GridPane grid) {
        int[][] t = new int[N][N];

        for (Node node : grid.getChildren()) {
            if (!(node instanceof TextField tf)) continue;

            Integer f = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (f == null) f = 0;
            if (c == null) c = 0;

            String s = tf.getText() == null ? "" : tf.getText().trim();
            if (s.isEmpty()) return false;

            int v;
            try { v = Integer.parseInt(s); } catch (Exception e) { return false; }
            if (v < 1 || v > N) return false;

            t[f][c] = v;
        }
        return filasValidas(t) && columnasValidas(t) && bloquesValidos(t);
    }

    // --------- helpers internos ----------
    private static boolean sameBlock(int r1, int c1, int r2, int c2) {
        int sr = (r1 / BLOCK_ROWS) * BLOCK_ROWS;
        int sc = (c1 / BLOCK_COLS) * BLOCK_COLS;
        return (r2 >= sr && r2 < sr + BLOCK_ROWS && c2 >= sc && c2 < sc + BLOCK_COLS);
    }

    private static boolean filasValidas(int[][] t) {
        for (int i = 0; i < N; i++) {
            boolean[] seen = new boolean[N + 1];
            for (int j = 0; j < N; j++) {
                int v = t[i][j];
                if (v < 1 || v > N || seen[v]) return false;
                seen[v] = true;
            }
        }
        return true;
    }

    private static boolean columnasValidas(int[][] t) {
        for (int j = 0; j < N; j++) {
            boolean[] seen = new boolean[N + 1];
            for (int i = 0; i < N; i++) {
                int v = t[i][j];
                if (v < 1 || v > N || seen[v]) return false;
                seen[v] = true;
            }
        }
        return true;
    }

    private static boolean bloquesValidos(int[][] t) {
        for (int br = 0; br < N; br += BLOCK_ROWS) {
            for (int bc = 0; bc < N; bc += BLOCK_COLS) {
                boolean[] seen = new boolean[N + 1];
                for (int i = 0; i < BLOCK_ROWS; i++) {
                    for (int j = 0; j < BLOCK_COLS; j++) {
                        int v = t[br + i][bc + j];
                        if (v < 1 || v > N || seen[v]) return false;
                        seen[v] = true;
                    }
                }
            }
        }
        return true;
    }
}
