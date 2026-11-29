package ie.tus.firesim.simulation;

abstract class Terrain {
    String name;
    int fuel;

    abstract boolean canBurn();

    abstract double getSpreadChance();

    @Override
    public String toString() {
        return name;
    }
}
