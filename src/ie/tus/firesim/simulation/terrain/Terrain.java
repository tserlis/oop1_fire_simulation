package ie.tus.firesim.simulation.terrain;

public sealed abstract class Terrain permits Ash, Urban, Water, Grassland, Forest {
    String name;
    int fuel;
    int burnSpeed;  // a rate of burn between 1 and 10


    public int getBurnSpeed() {
        return burnSpeed;
    };

    // triggered when cell containing this terrain is burning
    public void burn() {
        fuel -= burnSpeed;
    }

    public int getFuel() {
        return fuel;
    }

    public abstract Terrain copy();


    @Override
    public String toString() {
        return name;
    }
}
