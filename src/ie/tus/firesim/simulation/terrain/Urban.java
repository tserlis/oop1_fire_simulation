package ie.tus.firesim.simulation.terrain;

public final class Urban extends Terrain implements Flammable {

    public Urban() {
        this.name = "Urban";
        this.fuel = 85;
        this.burnSpeed = 2;
    }

    public Urban copy() {
        return new Urban();
    }

    @Override
    public double getSpreadChance() {
        return 75;
    }
}
