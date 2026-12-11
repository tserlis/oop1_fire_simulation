package ie.tus.firesim.simulation.terrain;

public final class Water extends Terrain {

    public Water() {
        this.name = "Water";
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
