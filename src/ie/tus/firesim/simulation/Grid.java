package ie.tus.firesim.simulation;


import ie.tus.firesim.simulation.terrain.Terrain;
import ie.tus.firesim.simulation.terrain.*;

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
            spreadToNeighbours(pos, weather);
            //TODO: spread algorithm here, get spread chance and do spread
            cell.update();
            if (cell.getFireState() == Cell.FireState.BURNT) {
                burningCells.remove(cell);
            }
        }
    }

    private void spreadToNeighbours(gridPosition pos, Weather weather) {
        for (int i = pos.col-1; i <= pos.col+1; i++) {
            if (i < 0 || i >= this.col) { //break if illegal value
                continue;
            }
            for (int j = pos.row-1; j <= pos.row+1; j++) {
               if (j < 0 || j >= this.row) { //skip if illegal value
                   continue;
               }
               else if (i == pos.col && j == pos.row) { // skip if matches centre cell
                   continue;
               }
               else {
                   Cell neighbour = grid[i][j];
                   Terrain terrain = neighbour.getTerrain();
                   if (terrain instanceof Ash || terrain instanceof Water) {
                       continue; //ash and water do not burn
                   }
                   else {
                       double terrainModifier = terrain.getSpreadChance();

                       // Check if affected by wind
                       double weatherModifier = weather.getHumidity() + weather.getTemperature() + weather.getRainfall()
                               + switch (weather.getWindDir()) {
                           case NORTH -> {
                               if (isInWindDir(i, j, pos.col, pos.row-1)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case NORTH_EAST -> {
                               if (isInWindDir(i, j, pos.col+1, pos.row-1)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case EAST -> {
                               if (isInWindDir(i, j, pos.col+1, pos.row)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case SOUTH_EAST -> {
                               if (isInWindDir(i, j, pos.col+1, pos.row+1)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case SOUTH -> {
                               if (isInWindDir(i, j, pos.col, pos.row+1)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case SOUTH_WEST -> {
                               if (isInWindDir(i, j, pos.col-1, pos.row+1)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case WEST -> {
                               if (isInWindDir(i, j, pos.col-1, pos.row)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                           case NORTH_WEST -> {
                               if (isInWindDir(i, j, pos.col-1, pos.row-1)) {
                                   yield weather.getWindSpeed();
                               }
                               else yield 0.0;
                           }
                       };
                   }
               }
            }
        }
    }

    private boolean isInWindDir(int cellX, int cellY, int windDirX, int windDirY) {
        if (cellX == windDirX && cellY == windDirY) {
            return true;
        }
        else return false;
    }

    public void startFire(int ignitionPointX, int ignitionPointY) {
        grid[ignitionPointX][ignitionPointY].ignite();
        burningCells.put(grid[ignitionPointX][ignitionPointY], new gridPosition(ignitionPointX, ignitionPointY));
    }
}
