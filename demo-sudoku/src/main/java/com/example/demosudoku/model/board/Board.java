package com.example.demosudoku.model.board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import com.example.demosudoku.utils.Solver;
import java.util.Arrays;

public class Board implements IBoard {
    private final int SIZE = 6;
    private final int BLOCK_ROWS = 2;
    private final int BLOCK_COLS = 3;

    private final List<List<Integer>> board = new ArrayList<>();
    private final Random random = new Random();

    public Board() {
        for (int i = 0; i < SIZE; i++) {
            List<Integer> row = new ArrayList<>(Collections.nCopies(SIZE, 0));
            board.add(row);
        }
        regenerate(); // ← genera puzzle resoluble
    }

    /** Limpia y genera un puzzle nuevo resoluble (2 números aleatorios por bloque). */
    public void regenerate() {
        // 1) solución completa
        int[][] solved = generateSolvedBoard();  // nunca null

        // 2) limpiar tablero visible
        for (int i = 0; i < SIZE; i++) Collections.fill(board.get(i), 0);

        // 3) por cada bloque 2×3, conservar 2 celdas aleatorias de la solución
        for (int br = 0; br < SIZE; br += BLOCK_ROWS) {
            for (int bc = 0; bc < SIZE; bc += BLOCK_COLS) {
                List<int[]> cells = new ArrayList<>();
                for (int i = 0; i < BLOCK_ROWS; i++)
                    for (int j = 0; j < BLOCK_COLS; j++)
                        cells.add(new int[]{br + i, bc + j});
                Collections.shuffle(cells, random);

                for (int k = 0; k < 2; k++) { // exactamente 2 por bloque
                    int r = cells.get(k)[0], c = cells.get(k)[1];
                    board.get(r).set(c, solved[r][c]);
                }
            }
        }
        // (Opcional) si quieres estar doblemente seguro:
        // while (!Solver.hasSolution(toArray())) regenerate();  // cuidado con bucle
    }

    /** Genera una solución completa 6×6 con bloques 2×3. */
    private int[][] generateSolvedBoard() {
        int[][] g = new int[SIZE][SIZE]; // todo ceros
        // truco para variar: remapea dígitos 1..6 aleatoriamente
        int[] map = {1,2,3,4,5,6};
        for (int i = 0; i < map.length; i++) {
            int j = random.nextInt(map.length);
            int tmp = map[i]; map[i] = map[j]; map[j] = tmp;
        }
        // resolver en orden fijo, pero con valores remapeados para diversidad
        solveWithRemap(g, map, 0, 0);
        return g;
    }

    private boolean solveWithRemap(int[][] g, int[] map, int r, int c) {
        if (r == 6) return true;
        int nr = (c == 5) ? r + 1 : r;
        int nc = (c == 5) ? 0     : c + 1;

        // orden aleatorio de intentos 1..6
        List<Integer> vals = Arrays.asList(1,2,3,4,5,6);
        Collections.shuffle(vals, random);

        for (int v : vals) {
            int real = map[v - 1];
            if (Solver.isValid(g, r, c, real)) {
                g[r][c] = real;
                if (solveWithRemap(g, map, nr, nc)) return true;
                g[r][c] = 0;
            }
        }
        return false;
    }

    private int[][] toArray() {
        int[][] a = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                a[i][j] = board.get(i).get(j);
        return a;
    }

    public List<List<Integer>> getBoard() { return board; }

    // Si tu IBoard te obliga a estos métodos, puedes dejarlos de adorno:
    @Override public boolean fillBlocks(int idx) { return true; }
    @Override public boolean isValid(int r, int c, int v) { return Solver.isValid(toArray(), r, c, v); }
}