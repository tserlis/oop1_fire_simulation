package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Grid {

    int row, col;
    private Cell[][] grid;

    // class for x,y coordinates of grid
    record gridPosition(int row, int col) {}

    // using a hashmap to store burning cells rather than searching entire 2d array for them each tick
    ArrayList<gridPosition> burningPositions = new ArrayList<>();

    // Using a second hashmap to store neighbours of burning cells
    HashMap<gridPosition, Cell> neighboursToBurningCells = new HashMap<>();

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
        ArrayList<gridPosition> newBurningPositions = new ArrayList<>(burningPositions);
        ArrayList<gridPosition> burntUpCells = new ArrayList<>();
        for (gridPosition pos : burningPositions) {
            newBurningPositions.addAll(spreadFire(pos, weather));
            grid[pos.col][pos.row].update();
            if (grid[pos.col][pos.row].isBurntUp()) {
                burntUpCells.add(pos);
            }
        }
        burningPositions.addAll(newBurningPositions);
        burningPositions.removeAll(burntUpCells);
    }

    private ArrayList<gridPosition> spreadFire(gridPosition burnerPos, Weather weather) {

        return null;
    }

    private HashMap<gridPosition, Cell> spreadToNeighbours(gridPosition burnerPos, Weather weather) {
        HashMap<gridPosition, Cell> ignitedCells = new HashMap<>(); //to store newly ignited cells
        for (Map.Entry<gridPosition, Cell> entry : neighboursToBurningCells.entrySet()) {
            gridPosition neighbourPos = entry.getKey();
            // Check that this neighbour is nearby
            if (neighbourPos.col > burnerPos.col+1 || neighbourPos.col < burnerPos.col-1) {
                continue;
            }
            else if (neighbourPos.row > burnerPos.row+1 || neighbourPos.row < burnerPos.row-1) {
                continue;
            }
            else {
                double spreadChance = calcSpreadChance(burnerPos, neighbourPos, weather);
                Random spreadRoll = new Random();
                if (spreadRoll.nextInt(100) >= spreadChance) {
                    grid[neighbourPos.col][neighbourPos.row].ignite();
                    ignitedCells.put(neighbourPos,  grid[neighbourPos.col][neighbourPos.row]);
                }
            }
        }
        return ignitedCells;
    }


    private HashMap<gridPosition, Cell> copyBurningCellsMap() {
        HashMap<gridPosition, Cell> newBurningCells = new HashMap<>();
        for (Map.Entry<gridPosition, Cell> entry : burningCells.entrySet()) {
            Cell cell = entry.getValue();
            gridPosition pos = entry.getKey();
            newBurningCells.put(pos, cell);
        }
        return newBurningCells;
    }

    private void getNeighbours(gridPosition pos) {
        for (int i = pos.col-1; i <= pos.col+1; i++) {
            if (!(i < 0 || i >= this.col)) {
                for (int j = pos.row-1;  j <= pos.row+1; j++) {
                    if (! ((j < 0 || j >= this.row) || (i == pos.col && j == pos.row))) {
                        gridPosition neighbourPos = new gridPosition(i, j);
                        if (!burningCells.containsKey(neighbourPos)) {
                            neighboursToBurningCells.put(neighbourPos, grid[i][j]);
                        }
                    }
                }
            }
        }
    }

    private double calcSpreadChance(gridPosition burnerPos, gridPosition neighbourPos, Weather weather) {
        double terrainModifier = grid[neighbourPos.col][neighbourPos.row].getTerrain().getSpreadChance();

        // Check if affected by wind
        double weatherModifier = weather.getHumidity() + weather.getTemperature() + weather.getRainfall()
                + switch (weather.getWindDir()) {
            case NORTH -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col, burnerPos.row-1)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case NORTH_EAST -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col+1, burnerPos.row-1)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case EAST -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col+1, burnerPos.row)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case SOUTH_EAST -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col+1, burnerPos.row+1)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case SOUTH -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col, burnerPos.row+1)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case SOUTH_WEST -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col-1, burnerPos.row+1)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case WEST -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col-1, burnerPos.row)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
            case NORTH_WEST -> {
                if (isInWindDir(neighbourPos.col, neighbourPos.row, burnerPos.col-1, burnerPos.row-1)) {
                    yield weather.getWindSpeed();
                }
                else yield 0.0;
            }
        };

        // do the spread
        return terrainModifier + weatherModifier / 100;
    }

    private boolean isInWindDir(int cellX, int cellY, int windDirX, int windDirY) {
        return cellX == windDirX && cellY == windDirY;
    }

    public void startFire(int ignitionPointX, int ignitionPointY) {
        grid[ignitionPointX][ignitionPointY].ignite();
        gridPosition ignitionPos = new gridPosition(ignitionPointX, ignitionPointY);
        burningPositions.add(ignitionPos);
        getNeighbours(ignitionPos);
    }

    //Check to end the simulation
    public boolean isFireOut() {
        return burningPositions.isEmpty();
    }
}
