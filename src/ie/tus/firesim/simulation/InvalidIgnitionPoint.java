package ie.tus.firesim.simulation;

//[T8] Custom Checked Exception Type
public class InvalidIgnitionPoint extends Exception {
    public InvalidIgnitionPoint(String message) {
        super(message);
    }

    public InvalidIgnitionPoint() {
        this("No Ignition Points Given");
    }

    //[T1] - Method overriding, uses super. and solves issue with inaccurate exception messages in simulation class
    @Override
    public String getMessage() {
        return "Invalid Ignition Point: " + super.getMessage();
    }
}
