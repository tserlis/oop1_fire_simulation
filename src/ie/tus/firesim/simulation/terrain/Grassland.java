package ie.tus.firesim.simulation.terrain;

public final class Grassland extends Terrain implements Flammable{

    public Grassland() {
        this.name = "Grassland";
        this.fuel = 40;
        this.burnSpeed = 6;
    }

    @Override
    public boolean canBurn() {
        return true;
    }

    @Override
    public double getSpreadChance() {
        return 60;
    }
}
