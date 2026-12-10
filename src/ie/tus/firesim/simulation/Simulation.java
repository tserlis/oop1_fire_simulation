package ie.tus.firesim.simulation;

import java.util.Scanner;

public class Simulation {


    static void main() {

        //Display welcome message
        System.out.println("Welcome to the fire simulation!");
        System.out.println("This is an application that allows the user to set up a specific terrain in a grid" +
                ", set up weather conditions, and then start and watch the spread of a fire across it.");

        Scanner input = new Scanner(System.in);
        System.out.println("Enter a size for the grid, or leave blank to use default (10 x 10): ");
        int size = input.nextInt();
        System.out.println("Choose an ignition point, as space separated ints: ");
        int x =  input.nextInt();
        int y =  input.nextInt();
        System.out.println("Now let's define weather conditions!\n" +
                "What temperature is it? (in Celsius)");
        double temp = input.nextDouble();
        System.out.println("What is the percentage humidity?");
        double humidity = input.nextDouble();
        System.out.println("What is the wind speed?");
        double windSpeed = input.nextDouble();
        System.out.println("What is the wind direction? (N, NE, E, SE, S, SW, W, NW):");
        String direction = input.next();
        WindDir windDir = switch(direction) {
            case "N" -> WindDir.NORTH;
            case "NE" -> WindDir.NORTH_EAST;
            case "E" -> WindDir.EAST;
            case "SE" -> WindDir.SOUTH_EAST;
            case "S" -> WindDir.SOUTH;
            case "SW" -> WindDir.SOUTH_WEST;
            case "W" -> WindDir.WEST;
            case "NW" -> WindDir.NORTH_WEST;
            default -> WindDir.NORTH;
        };
        System.out.println("What is the rainfall (in mm)?");
        double rainfall = input.nextDouble();
        Weather weather = new Weather(windSpeed, temp, humidity, rainfall, windDir);
        Grid grid = new Grid(size, size, weather);
        try {
            grid.startFire(x, y);
        }
        catch (InvalidIgnitionPoint e) {
            System.out.println("Invalid Ignition Point!");
        }

        while (true) {
            grid.drawGrid();
            if (grid.isFireOut()) {
                System.out.println("Complete");
                break;
            }
            System.out.println("Type 'N' to start next tick...");
            input.nextLine();
            grid.update();
        }
    }

}
