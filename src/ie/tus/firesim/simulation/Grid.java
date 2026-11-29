package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.Terrain;

public class Grid {

    private int row, col;

    private Cell[][] grid;

    // default constructor
    public Grid() {
        this(20,20);
    }

    public Grid(int row, int col) {
        this.row = row;
        this.col = col;

        grid = new Cell[row][col];

        for (int r = 0; r < row; r++) {
            for (int c = 0; c < col; c++) {
                // temp line
                Terrain terra = new Terrain("forest", 80);
                grid[r][c] = new Cell(terra);
            }
        }
    }

    public void printGrid() {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                System.out.print(grid[i][j].getCell() + " ");
            }
            System.out.println();
        }
    }
}
