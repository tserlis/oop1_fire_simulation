package ie.tus.firesim.simulation.terrain;

public final class Grassland extends Terrain implements Flammable{

    public Grassland() {
        super("Grassland", 40, 6);
    }

    @Override
    public Grassland copy() {
        return new Grassland();
    }

    @Override
    public double getSpreadChance() {
        return 60;
    }
}
