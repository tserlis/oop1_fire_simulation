package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.ArrayList;
import java.util.Random;

public class Grid {

    int row, col;
    private final Cell[][] grid;

    // class for x,y coordinates of grid
    record gridPosition(int row, int col) {}

    ArrayList<gridPosition> burningPositions = new ArrayList<>();

    ArrayList<gridPosition> neighboursToBurningCells = new ArrayList<>();

    Weather weather;

    public Grid (int row, int col, Weather weather) {
        this.row = row;
        this.col = col;
        grid = new Cell[row][col];
        this.weather = weather;


        //TODO: INITIALIZE ALL CELLS PROPERLY USING USER CHOSEN TERRAIN
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                grid[i][j] = new Cell(new Forest());
            }
        }
    }

    public void drawGrid() {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                System.out.print(grid[i][j].toString() + " ");
            }
            System.out.println();
        }
    }

    public void startFire(int ignitionPointX, int ignitionPointY) {
        grid[ignitionPointX][ignitionPointY].ignite();
        gridPosition ignitionPos = new gridPosition(ignitionPointX, ignitionPointY);
        burningPositions.add(ignitionPos);
        getNeighbours(ignitionPos);
    }

    // Finds neighbours of a specific burning cell
    private void getNeighbours(gridPosition pos) {
        for (int i = pos.col-1; i <= pos.col+1; i++) {
            if (!(i < 0 || i >= this.col)) {
                for (int j = pos.row-1;  j <= pos.row+1; j++) {
                    if (! ((j < 0 || j >= this.row) || (i == pos.col && j == pos.row))) {
                        gridPosition neighbourPos = new gridPosition(i, j);
                        if (!burningPositions.contains(neighbourPos)) {
                            neighboursToBurningCells.add(neighbourPos);
                        }
                    }
                }
            }
        }
    }

    //Check to end the simulation
    public boolean isFireOut() {
        return burningPositions.isEmpty();
    }

    public void update() {
        ArrayList<gridPosition> newBurningPositions = new ArrayList<>(burningPositions);
        ArrayList<gridPosition> burntUpCells = new ArrayList<>();
        for (gridPosition pos : burningPositions) {
            newBurningPositions.addAll(spreadFire(pos));
            grid[pos.col][pos.row].update();
            if (grid[pos.col][pos.row].isBurntUp()) {
                burntUpCells.add(pos);
            }
        }
        burningPositions.addAll(newBurningPositions);
        burningPositions.removeAll(burntUpCells);
    }

    private ArrayList<gridPosition> spreadFire(gridPosition burnerPos) {
        ArrayList<gridPosition> ignitedCells = new ArrayList<>();
        // Roll for spread to each neighbour
        for (gridPosition neighbourPos : neighboursToBurningCells) {
            // Check that this neighbour is nearby
            if (neighbourPos.col <= burnerPos.col + 1 && neighbourPos.col >= burnerPos.col-1 &&
                    neighbourPos.row <= burnerPos.row+1 && neighbourPos.row >= burnerPos.row-1)
            {
                double spreadChance = calcSpreadChance(burnerPos, neighbourPos);
                Random spreadRoll = new Random();
                if (spreadRoll.nextDouble() < spreadChance) {
                    grid[neighbourPos.col][neighbourPos.row].ignite();
                    ignitedCells.add(neighbourPos);
                }
            }
        }

        // remove any neighbours which are now burning
        for (gridPosition ignitedCell : ignitedCells) {
            neighboursToBurningCells.remove(ignitedCell);
            getNeighbours(ignitedCell);
        }
        return ignitedCells;
    }

    private double calcSpreadChance(gridPosition burnerPos, gridPosition neighbourPos) {
        Terrain terrain = grid[neighbourPos.row][neighbourPos.col].getTerrain();
        if (terrain instanceof Flammable) {
            double baseChance = terrain.getSpreadChance() / 10;

            // Multiply base chance by weather modifiers
            // Humidity and rainfall reduce
            double humidityMod = 1 - weather.getHumidity()/100;

            double rainfallMod = 1 - Math.min(weather.getRainfall()/50, 1);
            // temperate increases
            double tempMod = 1 - ((15 - weather.getTemperature())/100);

            // If downwind, chance increases, upwind chance decreases
            double windAlignment = weather.getWindDir().alignmentWith(neighbourPos.row - burnerPos.row,
                                                                        neighbourPos.col - burnerPos.col);
            double windStrength = Math.min(weather.getWindSpeed() / 60, 1.0);

            double windMod = 1 + windAlignment * windStrength;

            // clamp result to 0-1 and return
            return Math.clamp(baseChance * humidityMod * rainfallMod * tempMod * windMod * windStrength, 0.0, 1.0);

        }
        // Terrain is not flammable (water or ash)
        else {
            return 0.0;
        }
    }

    private double _calcSpreadChance(gridPosition burnerPos, gridPosition neighbourPos) {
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
}
