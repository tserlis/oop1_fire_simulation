package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Simulation {

    private static Scanner input = new Scanner(System.in);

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

        WindDir windDir;
        while (true) {
            System.out.println("What direction is the wind blowing? (N, NE, E, SE, S, SW, W, NW):");
            try {
                windDir = WindDir.windDirLookup(input.nextLine());
                break;
            }
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        double rainfall = readDouble("How much rain is falling (in mm)? ", "Rainfall cannot be negative!",
                rf -> rf >= 0);
        var weather = new Weather(windSpeed, temp, humidity, rainfall, windDir);

        //Terrain creation
        ArrayList<Terrain> terrains = new ArrayList<>();
        while (true) {
            try {
                System.out.println("Now it's time to create our terrain!\nChoose Terrain types\nAvailable options are: ");
                System.out.println(TerrainTypes.options());
                System.out.println("Choose your terrain types separated by spaces (e.g. F G W)");
                String[] chosenTerrainTypes = input.nextLine().split(" ");
                for (String s : chosenTerrainTypes) {
                    terrains.add(TerrainTypes.fromCode(s).create());
                }
                if (terrains.isEmpty()) {
                    throw new IllegalArgumentException("You must choose at least one Terrain type.");
                }
                break;
            }
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        // Grid constructor, e.g. of method reference
        Grid grid = new Grid(size, weather, terrains.toArray(Terrain[]::new));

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
