package ie.tus.firesim.simulation;

public class InvalidIgnitionPoint extends Exception {
    public InvalidIgnitionPoint(String message) {
        super(message);
    }

    public InvalidIgnitionPoint() {
        this("No Ignition Points Given");
    }

    //Method overriding, uses super. and solves issue with inaccurate exception messages in simulation class
    @Override
    public String getMessage() {
        return "Invalid Ignition Point: " + super.getMessage();
    }
}
