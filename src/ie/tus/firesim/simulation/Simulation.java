package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Simulation {


    static void main() {

        //Display welcome message
        System.out.println("Welcome to the fire simulation!");
        System.out.println("This is an application that allows the user to set up a specific terrain in a grid" +
                ", set up weather conditions, and then start and watch the spread of a fire across it.");

        boolean gridConstructed = false;
        var input = new Scanner(System.in);
        Grid grid = null;
        while (!gridConstructed) {
            try {
                System.out.println("Enter a size for the grid: (a single int) ");
                int size = input.nextInt();
                if (size <= 0) {
                    throw new IllegalArgumentException("Grid can not be size zero or negatively sized!");
                }
                System.out.println("Choose an ignition point, as space separated ints: ");
                int x = input.nextInt();
                int y = input.nextInt();
                System.out.println("Now let's define weather conditions!\n" +
                        "What temperature is it? (in Celsius)");
                double temp = input.nextDouble();
                System.out.println("What is the percentage humidity?");
                double humidity = input.nextDouble();
                if (humidity > 100 || humidity < 0) {
                    throw new IllegalArgumentException("Invalid Humidity Value");
                }
                System.out.println("What is the wind speed?");
                double windSpeed = input.nextDouble();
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
                System.out.println("Invalid Ignition Point!");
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

}
