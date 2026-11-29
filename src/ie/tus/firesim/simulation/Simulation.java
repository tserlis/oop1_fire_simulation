package ie.tus.firesim.simulation;

import java.util.Scanner;

public class Simulation {


    public static void main(String[] args) {
        System.out.println("Welcome to the fire simulation.");
        Scanner input = new Scanner(System.in);
        System.out.println("Type 'y' to begin the simulation...");
        System.out.println("Enter a size for the grid: ");
        int size = input.nextInt();
        Grid grid = new Grid(size, size);
        System.out.println("Choose an ignition point, as space separated ints: ");
        int x =  input.nextInt();
        int y =  input.nextInt();
        grid.startFire(x, y);

        while (true) {
            grid.drawGrid();
            grid.update();
            if (grid.isBurntUp()) {
                System.out.println("Complete");
                break;
            }
            System.out.println("Type 'N' to start next tick...");
            input.nextLine();
        }
        grid.drawGrid();
    }

}
