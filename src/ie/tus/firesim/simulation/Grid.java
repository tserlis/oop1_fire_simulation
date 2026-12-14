package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public class Grid {

    private final int row;
    private final int col;
    private final Cell[][] grid;

    public Cell getCell(int x, int y) {
        return grid[x][y];
    }

    private final Random random = new Random();

    @SuppressWarnings({"FieldMayBeFinal", "CanBeFinal"})
    private ArrayList<GridPosition> burningPositions = new ArrayList<>();

    private final Weather weather;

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
        int width = String.valueOf(Math.max(row, col) - 1).length();
        String numFormat = "%" + width + "d";
        String cellFormat = "%" + width + "s";
        StringBuilder sb = new StringBuilder();
        sb.append("Grid: \n");
        //Number the columns
        sb.append(" ".repeat(width + 1));
        for (int i = 0; i < col; i++) {
            sb.append(String.format(numFormat, i)).append(" ");
        }
        sb.append("\n");
        // Number the rows and display the cells
        for (int i = 0; i < row; i++) {
            sb.append(String.format(numFormat, i)).append(" ");
            for (int j = 0; j < col; j++) {
                sb.append(String.format(cellFormat, grid[i][j])).append(" ");
            }
            sb.append("\n");
        }
        // Add legend
        sb.append("Legend:\n T -> Forest, , -> Grassland, # -> Urban, ~ -> Water, . -> Ash, * -> Burning\n");

        System.out.println(sb);
    }

    public void startFire(GridPosition... ignitionPoints) throws InvalidIgnitionPoint {
        if (ignitionPoints.length == 0) {
            throw new InvalidIgnitionPoint();
        }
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
            if (grid[neighbourPos.row()][neighbourPos.col()].isSafe()) {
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
            // If downwind, chance increases, upwind chance decreases
            double windAlignment = weather.getWindDir().alignmentWith(neighbourPos.row() - burnerPos.row(),
                    neighbourPos.col() - burnerPos.col());

            return f.getWeatherAdjustedSpreadChance(weather, windAlignment);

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

    /**
     * Gets the number of burnt and unburnt cells in the grid
     * @return an int array with two values, [0] is the number of burnt cells, [1] the number of unburnt cells
     */
    public int[] getNumberOfBurntUnburntCells() {
        int burntCount = 0;
        int unburntCount = 0;
        for  (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                if  (grid[i][j].isBurntUp()) {
                    burntCount++;
                }
                else {
                    unburntCount++;
                }
            }
        }
        return new int[] {burntCount, unburntCount};
    }

    public int countCells(Predicate<Cell> cellCondition) {
        int count = 0;
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                if (cellCondition.test(grid[i][j])) {
                    count++;
                }
            }
        }
        return count;
    }

}
