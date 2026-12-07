package ie.tus.firesim.simulation;


import ie.tus.firesim.simulation.terrain.Forest;

import java.util.HashMap;
import java.util.Map;

public class Grid {

    int row, col;
    private Cell[][] grid;

    //Check to end the simulation
    public boolean isBurntUp() {
        return burningCells.isEmpty();
    }

    // class for x,y coordinates of grid
    record gridPosition(int row, int col) {}

    // using a hashmap to store burning cells rather than searching entire 2d array for them each tick
    HashMap<Cell, gridPosition> burningCells = new HashMap<>();

    public Grid (int row, int col) {
        this.row = row;
        this.col = col;
        grid = new Cell[row][col];

        //TODO: INITALIZE ALL CELLS PROPERLY USING USER CHOSEN TERRAIN
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                grid[i][j] = new Cell(new Forest());
            }
        }
    }

    public Grid() {
        this(10, 10);
    }

    public void drawGrid() {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                System.out.print(grid[i][j].toString() + " ");
            }
            System.out.println();
        }
    }

    public void update(Weather weather) {
        // for each burning cell
        // run spread algorithm
        // burn the cell
        for (Map.Entry<Cell, gridPosition> entry : burningCells.entrySet()) {
            Cell cell = entry.getKey();
            gridPosition pos = entry.getValue();
            // what values do i need to get?
            // weather variables, terrain,
            //TODO: spread algorithm here, get spread chance and do spread
            cell.update();
            if (cell.getFireState() == Cell.FireState.BURNT) {
                burningCells.remove(cell);
            }
        }
    }

    public void startFire(int ignitionPointX, int ignitionPointY) {
        grid[ignitionPointX][ignitionPointY].ignite();
        burningCells.put(grid[ignitionPointX][ignitionPointY], new gridPosition(ignitionPointX, ignitionPointY));
    }
}
