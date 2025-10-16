package com.example.demosudoku.utils;


public final class Solver {
    private Solver() {}

    public static boolean solve(int[][] g) {
        int[] pos = findEmpty(g);
        if (pos == null) return true; // resuelto
        int r = pos[0], c = pos[1];
        for (int v = 1; v <= 6; v++) {
            if (isValid(g, r, c, v)) {
                g[r][c] = v;
                if (solve(g)) return true;
                g[r][c] = 0;
            }
        }
        return false;
    }

    public static boolean hasSolution(int[][] g) {
        int[][] copy = copyOf(g);
        return solve(copy);
    }

    public static boolean isValid(int[][] g, int r, int c, int v) {
        // fila
        for (int j = 0; j < 6; j++) if (g[r][j] == v) return false;
        // columna
        for (int i = 0; i < 6; i++) if (g[i][c] == v) return false;
        // bloque 2×3
        int sr = (r / 2) * 2, sc = (c / 3) * 3;
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 3; j++)
                if (g[sr + i][sc + j] == v) return false;
        return true;
    }

    private static int[] findEmpty(int[][] g) {
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 6; j++)
                if (g[i][j] == 0) return new int[]{i, j};
        return null;
    }

    private static int[][] copyOf(int[][] g) {
        int[][] c = new int[6][6];
        for (int i = 0; i < 6; i++) System.arraycopy(g[i], 0, c[i], 0, 6);
        return c;
    }
}
