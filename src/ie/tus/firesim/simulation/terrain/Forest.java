package ie.tus.firesim.simulation.terrain;

public final class Forest extends Terrain implements Flammable {

    public Forest() {
        this.name = "Forest";
        this.fuel = 90;
        this.burnSpeed = 10;
    }

    @Override
    public Forest copy() {
        return new Forest();
    }

    @Override
    public double getSpreadChance() {
        return 90;
    }
}
