package ie.tus.firesim.simulation.terrain;

public final class Urban extends Terrain implements Flammable {

    public Urban() {
        super("Urban", 85, 2);
    }

    @Override
    public Urban copy() {
        return new Urban();
    }

    @Override
    public double getSpreadChance() {
        return 75;
    }
}
