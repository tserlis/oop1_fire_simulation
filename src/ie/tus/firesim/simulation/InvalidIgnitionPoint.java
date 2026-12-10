package ie.tus.firesim.simulation;

public class InvalidIgnitionPoint extends Exception {
    public InvalidIgnitionPoint(String message) {
        super(message);
    }

    public InvalidIgnitionPoint() {
        this("Invalid Ignition Point");
    }
}
