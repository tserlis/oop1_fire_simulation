package ie.tus.firesim.simulation.terrain;

public final class Ash extends Terrain {

    public Ash() {
        super("Ash", 0, 0);
    }

    @Override
    public Ash copy() {
        return new Ash();
    }

}
