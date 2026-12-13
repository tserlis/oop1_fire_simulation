package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.function.Predicate;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Simulation {

    private static Scanner input = new Scanner(System.in);


    static void _main() {

        Grid grid = null;
        while (!gridConstructed) {
            try {
                System.out.println("Choose an ignition point, as space separated ints: ");
                int x = input.nextInt();
                int y = input.nextInt();


                // Set up Terrain
                System.out.println("Choose type of terrain: (A)sh, (G)rassland, (F)orest, (U)rban, (W)ater: ");
                char terrainChoice = input.next().charAt(0);
                Terrain terrain = switch(terrainChoice) {
                    case 'A' -> new Ash();
                    case 'G' -> new Grassland();
                    case 'F' -> new Forest();
                    case 'U' -> new Urban();
                    case 'W' -> new Water();
                    default -> throw new IllegalArgumentException("Not a type of terrain! Try again");
                };
                input.nextLine();   //clear buffer

            grid = new Grid(size, size, weather, terrain);
            grid.startFire(x, y);
            gridConstructed = true;
            }
            catch (InputMismatchException e) {
                System.out.println("Please use the correct types as input");
                input.nextLine();
            }
            catch (InvalidIgnitionPoint e) {
                System.out.println(e.getMessage());
            }
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        while (true) {
            grid.drawGrid();
            if (grid.isFireOut()) {
                System.out.println("Complete");
                break;
            }
            System.out.println("Wind speed: " + grid.getWeather().getWindLabel());
            int numOfBurningCells = grid.getBurningPositions().size();
            System.out.println("Burning Cells: " + numOfBurningCells);
            System.out.println("Press Enter to start next tick...");
            input.nextLine();
            grid.update();
        }
    }

    static void main() {
        //Display welcome message
        System.out.println("Welcome to the fire simulation!");
        System.out.println("This is an application that allows the user to set up a specific terrain in a grid" +
                ", set up weather conditions, and then start and watch the spread of a fire across it.");

        int size = readInt("Enter a size for the grid as a single int:", "Grid size cannot be zero or " +
                "negative!", s -> s > 0);

        System.out.println("Now let's define weather conditions!");
        double temp = readDouble("What temperature is it? (In Celsius) ");

        double humidity = readDouble("What is the percentage humidity? ", "Humidity must be a value between " +
                "0 and 100", h -> h >= 0 && h <=100 );

        double windSpeed = readDouble("What is the wind speed in km/h?", "Wind speed cannot be negative!",
                ws -> ws >= 0);

        System.out.println("What is the wind direction? (N, NE, E, SE, S, SW, W, NW):");
        String direction = input.next();
        WindDir windDir = switch (direction) {
            case "N" -> WindDir.NORTH;
            case "NE" -> WindDir.NORTH_EAST;
            case "E" -> WindDir.EAST;
            case "SE" -> WindDir.SOUTH_EAST;
            case "S" -> WindDir.SOUTH;
            case "SW" -> WindDir.SOUTH_WEST;
            case "W" -> WindDir.WEST;
            case "NW" -> WindDir.NORTH_WEST;
            default -> throw new InputMismatchException();
        };
        System.out.println("What is the rainfall (in mm)?");
        double rainfall = input.nextDouble();
        var weather = new Weather(windSpeed, temp, humidity, rainfall, windDir);
    }

    private static int readInt(String prompt, String errMsg, Predicate<Integer> isValid) {
        System.out.println(prompt);
        String line = input.nextLine();
        while (true) {
            try {
                int value = Integer.parseInt(line);
                if (isValid.test(value)) {
                    input.close();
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

    //Overloaded methods
    private static double readDouble(String prompt) {
        return readDouble(prompt, "", d -> true);
    }
    //Helper method used to read user input, example of Predicate, lambda and overloading
    private static double readDouble(String prompt, String errMsg, Predicate<Double> isValid) {
        System.out.println(prompt);
        String line = input.nextLine();
        while (true) {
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

}
