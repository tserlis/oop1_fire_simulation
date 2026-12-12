package ie.tus.firesim.simulation.terrain;

public final class Water extends Terrain {

    public Water() {
        super("Water", 0, 0);
    }

    @Override
    public Water copy() {
        return new Water();
    }
}
