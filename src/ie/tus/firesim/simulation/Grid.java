package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Grid {

    private final int row;
    private final int col;
    private final Cell[][] grid;

    public Weather getWeather() {
        return weather;
    }

    public int getRowSize() {
        return row;
    }

    public int getColSize() {
        return col;
    }

    public Cell getCell(int x, int y) {
        return grid[x][y];
    }

    private Random random = new Random();

    private ArrayList<GridPosition> burningPositions = new ArrayList<>();

    private Weather weather;

    //Grid constructor: e.g. of constructor chaining, overloading, and varargs
    public Grid(int row, int col, Weather weather, Terrain... terrains) {
        this.row = row;
        this.col = col;
        this.weather = weather;
        this.grid = new Cell[row][col];

        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                grid[i][j] = new Cell(terrains[random.nextInt(terrains.length)].copy());
            }
        }
    }

    public Grid(int size, Weather weather, Terrain... terrains) {
        this(size, size, weather, terrains);
    }

    public void drawGrid() {
        StringBuilder sb = new StringBuilder();
        sb.append("Grid: \n");
        //Number the columns
        sb.append("  ");
        for (int i = 0; i < col; i++) {
            sb.append(i).append(" ");
        }
        sb.append("\n");
        for (int i = 0; i < row; i++) {
            sb.append(i).append(" ");
            for (int j = 0; j < col; j++) {
                sb.append(grid[i][j].toString()).append(" ");
            }
            sb.append("\n");
        }
        System.out.println(sb.toString());
    }

    public void startFire(GridPosition... ignitionPoints) {
        for (GridPosition ignitionPoint : ignitionPoints) {
            grid[ignitionPoint.row()][ignitionPoint.col()].ignite();
            burningPositions.add(ignitionPoint);
        }
    }

    // Finds neighbours of a specific burning cell
    private ArrayList<GridPosition> getNeighbours(GridPosition pos) {
        ArrayList<GridPosition> neighbours = new ArrayList<>();
        for (int i = pos.row()-1; i <= pos.row()+1; i++) {
            if (!(i < 0 || i >= this.row)) {
                for (int j = pos.col()-1;  j <= pos.col()+1; j++) {
                    if (! ((j < 0 || j >= this.col) || (i == pos.row() && j == pos.col()))) {
                        GridPosition neighbourPos = new GridPosition(i, j);
                        neighbours.add(neighbourPos);
                    }
                }
            }
        }
        return neighbours;
    }

    //Check to end the simulation
    public boolean isFireOut() {
        return burningPositions.isEmpty();
    }

    public void update() {
        ArrayList<GridPosition> newBurningPositions = new ArrayList<>();
        ArrayList<GridPosition> burntUpCells = new ArrayList<>();
        for (GridPosition pos : burningPositions) {
            newBurningPositions.addAll(spreadFire(pos));
            grid[pos.row()][pos.col()].update();
            if (grid[pos.row()][pos.col()].isBurntUp()) {
                burntUpCells.add(pos);
            }
        }
        burningPositions.addAll(newBurningPositions);
        burningPositions.removeAll(burntUpCells);
    }

    private ArrayList<GridPosition> spreadFire(GridPosition burnerPos) {
        ArrayList<GridPosition> ignitedCells = new ArrayList<>();
        // Roll for spread to each neighbour
        for (GridPosition neighbourPos : getNeighbours(burnerPos)) {
            //Check that neighbour isn't already burning or burnt up
            if (grid[neighbourPos.row()][neighbourPos.col()].getFireState() == Cell.FireState.SAFE) {
                double spreadChance = calcSpreadChance(burnerPos, neighbourPos);
                if (random.nextDouble() < spreadChance) {
                    grid[neighbourPos.row()][neighbourPos.col()].ignite();
                    ignitedCells.add(neighbourPos);
                }
            }
        }
        return ignitedCells;
    }

    private double calcSpreadChance(GridPosition burnerPos, GridPosition neighbourPos) {
        Terrain terrain = grid[neighbourPos.row()][neighbourPos.col()].getTerrain();
        if (terrain instanceof Flammable f) {
            double baseChance = f.getSpreadChance() / 100;

            // Multiply base chance by weather modifiers
            // Humidity and rainfall reduce
            double humidityMod = 1 - weather.getHumidity()/100;

            double rainfallMod = 1 - Math.min(weather.getRainfall()/50, 1);
            // temperature increases
            double tempMod = 1 - ((15 - weather.getTemperature())/100);

            // If downwind, chance increases, upwind chance decreases
            double windAlignment = weather.getWindDir().alignmentWith(neighbourPos.row() - burnerPos.row(),
                                                                        neighbourPos.col() - burnerPos.col());
            double windStrength = Math.min(weather.getWindSpeed() / 60, 1.0);

            double windMod = 1 + windAlignment * windStrength;

            // clamp result to 0-1 and return
            return Math.clamp(baseChance * humidityMod * rainfallMod * tempMod * windMod, 0.0, 1.0);

        }
        // Terrain is not flammable (water or ash)
        else {
            return 0.0;
        }
    }

    // An example of defensive copy getter --- used to display num of cells burning each tick in simulation main method
    public List<GridPosition> getBurningPositions() {
        return List.copyOf(burningPositions);
    }

}
