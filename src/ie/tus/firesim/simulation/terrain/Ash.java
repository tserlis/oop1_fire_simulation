package ie.tus.firesim.simulation.terrain;

public final class Ash extends Terrain {

    public Ash() {
        this.name = "Ash";
        this.fuel = 0;
        this.burnSpeed = 0;
    }

    @Override
    public boolean canBurn() {
        return false;
    }

    @Override
    public double getSpreadChance() {
        return 0;

    }
}
