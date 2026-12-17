package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import java.util.Scanner;

public class Simulation {

    private static final Scanner input = new Scanner(System.in);

    //[F5][T7] Date/Time API - Length of each simulated Tick
    private static final Duration TICK_LENGTH = Duration.ofMinutes(10);

    //[F6][T7] Date/Time API - pause between autoplay ticks
    private static final Duration autoPlayPauseLength = Duration.ofMillis(1500);

    static void main() {

        //Display welcome message
        System.out.println("Welcome to the fire simulation!");
        
        System.out.println("This is an application that allows the user to set up a specific terrain in a grid" +
                ", set up weather conditions, and then start and watch the spread of a fire across it.");
        //[F1][T4] Lambdas & Predicate - validation rule passed in as a lambda
        int size = readInt("Enter a size for the grid as a single int: (or leave empty to use default of 10)",
                "Grid size cannot be zero or negative!", s -> s > 0, 10);

        
        System.out.println("Now let's define weather conditions!");
        //[F3] Set weather conditions
        double temp = readDouble("What temperature is it? (In Celsius) (or leave empty to use default 20C)", 20.0);
        //[T4] Lambdas & Predicate
        double humidity = readDouble("What is the percentage humidity? (or leave empty to use default 80%)",
                "Humidity must be a value between 0 and 100", h -> h >= 0 && h <=100, 80.0 );
        double windSpeed = readDouble("What is the wind speed in km/h? (or leave empty to use default 25km/h)",
                "Wind speed cannot be negative!", ws -> ws >= 0, 25.0);

        //[T8] Unchecked Exceptions
        WindDir windDir;
        while (true) {
            System.out.println("What direction is the wind blowing towards? (N, NE, E, SE, S, SW, W, NW):");
            try {
                windDir = WindDir.windDirLookup(input.nextLine());
                break;
            }
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        double rainfall = readDouble("How much rain is falling in mm? (or leave empty to use default 10mm)",
                "Rainfall cannot be negative!",rf -> rf >= 0, 10.0);
        //[T6] LVTI - infers the type Weather
        var weather = new Weather(windSpeed, temp, humidity, rainfall, windDir);
        System.out.println("Weather conditions set:\n" + weather);
        //[F2] Choose Terrain mix
        ArrayList<Terrain> terrains = createTerrains();

        //[T4][T6] Method references
        Grid grid = new Grid(size, weather, terrains.toArray(Terrain[]::new));

        grid.drawGrid();
        //[F4][T4] Creates ignitions points -- these lambdas use the effectively final variables of size and grid
        ArrayList<GridPosition> ignitionPoints = getIgnitionPoints((r,c) ->
                        r >= 0 && r < size
                        && c >= 0 && c < size,
                        (r, c) -> grid.getCell(r, c).getTerrain() instanceof Flammable);

        //[T8] Checked Exceptions using custom exception type
        try {
            grid.startFire(ignitionPoints.toArray(GridPosition[]::new));
        } catch (InvalidIgnitionPoint e) {
            System.out.println(e.getMessage());
        }
        
        System.out.println("Well done!\nSimulation starting...\n");
        //[F5][T7] Simulation time -- Date API
        LocalDateTime startTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        System.out.println("Fire started at: " + formatter.format(startTime));
        LocalDateTime simTime = startTime;
        int tickCount = 0;

        boolean autoPlay = false;

        //[F5] Main loop drawing and updating the grid
        while (true) {
            grid.drawGrid();
            if (grid.isFireOut()) {
                
                System.out.println("Fire is out! No cells currently burning!");
                break;
            }
            System.out.printf("%d cells currently burning!", grid.getBurningPositions().size());
            
            System.out.println("\nSim Time: " + formatter.format(simTime));
            System.out.println("\nEach tick is " +TICK_LENGTH.toMinutes() + " minutes.\n");
            if (!autoPlay) {
                System.out.println("Press enter to start next update tick, or press 'a' to start autoplay, or 'q' to quit");
                String line = input.nextLine().trim().toLowerCase();
                if (line.equals("a")) { //[F6] User selects autoplay
                    autoPlay = true;
                }
                else if (line.equals("q")) {    //[F7] User quits early
                    break;
                }
            }
            else {
                try {
                    Thread.sleep(autoPlayPauseLength);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    autoPlay = false;
                }
            }

            grid.update();
            tickCount++;
            simTime = simTime.plus(TICK_LENGTH);
        }

        // [F8] fire sim summary
        Duration timeBurning = Duration.between(startTime, simTime);
        System.out.printf("\nFire burned for %d hours and %d minutes over the course of %d ticks",
                timeBurning.toHours(), timeBurning.toMinutesPart(), tickCount);
        // [T4] Method References
        int numOfBurntCells = grid.countCells(Cell::isBurntUp);
        int numOfUnburntCells =  grid.countCells(Cell::isSafe);
        System.out.printf("""
                                
                                %d cells burned up and turned to ash in this time
                                and %d cells remain safe at the end of the simulation.
                                There are %d cells still burning.""",
                numOfBurntCells, numOfUnburntCells, grid.getBurningPositions().size());

    }

    //[T4][T8] Lambdas, Unchecked Exceptions
    private static int readInt(String prompt, String errMsg,
                               Predicate<Integer> isValid, int defaultValue) {
        while (true) {
            
            System.out.println(prompt);
            String line = input.nextLine();
            if (line.isBlank()) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(line);
                if (isValid.test(value)) {
                    return value;
                }
                else {
                    System.out.println(errMsg);
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number!");
            }
        }
    }

    //[T6] Method Overloading
    private static double readDouble(String prompt, double defaultValue) {
        return readDouble(prompt, "", d -> true, defaultValue);
    }
    //[T4][T6] Overloading & Lambdas/Predicate
    private static double readDouble(String prompt, String errMsg, Predicate<Double> isValid, double defaultValue) {
        while (true) {
            System.out.println(prompt);
            String line = input.nextLine();
            if (line.isBlank()) {
                return defaultValue;
            }
            try {
                double value = Double.parseDouble(line);
                if (isValid.test(value)) {
                    return value;
                }
                else {
                    System.out.println(errMsg);
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number!");
            }
        }
    }

    private static ArrayList<Terrain> createTerrains() {
        ArrayList<Terrain> terrains = new ArrayList<>();
        while (true) {
            try {
                
                System.out.println("Now it's time to create our terrain!\nChoose Terrain types\nAvailable options are: ");
                
                System.out.println(TerrainTypes.options());
                
                System.out.println("Choose your terrain types separated by spaces (e.g. F G W)\n" +
                        "Repeat a type to make it more common");
                String line = input.nextLine();
                if (line.isBlank()) {
                    throw new IllegalArgumentException("You must choose at least one Terrain type.");
                }
                String[] chosenTerrainTypes = line.trim().split("\\s+");
                for (String s : chosenTerrainTypes) {
                    terrains.add(TerrainTypes.fromCode(s).create());
                }
                boolean isFlammableTerrainPresent = false;
                //Check there is burnable terrain present
                for (Terrain terrain : terrains) {
                    if (terrain instanceof Flammable) {
                        isFlammableTerrainPresent = true;
                        break;
                    }
                }
                if (!isFlammableTerrainPresent) {
                    throw new IllegalArgumentException("No flammable terrain present" +
                            "\nThere must be at least one type of flammable terrain!");
                }
                break;
            }
            catch (IllegalArgumentException e) {
                
                System.out.println(e.getMessage());
                terrains.clear();   //remove any leftover terrains
            }
        }
        return terrains;
    }

    //[T4][T8] Lambdas, BiPredicates, Checked Exceptions Using Custom Exception Type
    private static ArrayList<GridPosition> getIgnitionPoints(BiPredicate<Integer, Integer> areValidCoords,
                                                      BiPredicate<Integer, Integer> isFlammableCell) {
        ArrayList<GridPosition> ignitionPoints = new ArrayList<>();
        selectIgnitionPoints:
        while (true) {
            try {
                
                System.out.println("Select your ignition point\nUse space separated integers for [row] [column] ");
                String line = input.nextLine().trim();
                String[] coords = line.split("\\s+");
                if (coords.length != 2) {
                    throw new InvalidIgnitionPoint("Incorrect number of coordinates given!");
                }

                GridPosition ignitionPoint = new GridPosition(Integer.parseInt(coords[0]), Integer.parseInt(coords[1]));
                if (!areValidCoords.test(ignitionPoint.row(), ignitionPoint.col())) {
                    throw new InvalidIgnitionPoint("Coordinates must be a position on the grid");
                }
                else if (!isFlammableCell.test(ignitionPoint.row(), ignitionPoint.col())) {
                    throw new InvalidIgnitionPoint("Chosen cell must be flammable!");
                }
                else if (ignitionPoints.contains(ignitionPoint)) {
                    throw new InvalidIgnitionPoint("Ignition point already exists!");
                }
                else {
                    ignitionPoints.add(ignitionPoint);
                    while (true) {
                        System.out.printf("Ignition point: %d, %d\nWould you like to add more? Y/N%n", ignitionPoint.row(),
                                ignitionPoint.col());
                        line = input.nextLine().trim();
                        if (line.equalsIgnoreCase("N")) {
                            break selectIgnitionPoints;
                        } else if (line.equalsIgnoreCase("Y")) {
                            break; //Just break from inner loop
                        } else {
                            System.out.println("Invalid choice, try again!");
                        }
                    }

                }

            } catch (InvalidIgnitionPoint e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number!");
            }
        }

        return ignitionPoints;
    }

}
