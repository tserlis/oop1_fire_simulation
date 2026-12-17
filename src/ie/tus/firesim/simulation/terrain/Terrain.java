package ie.tus.firesim.simulation.terrain;
//[T1] inheritance, abstract classes, sealed classes
public sealed abstract class Terrain permits Ash, Urban, Water, Grassland, Forest {
    private final String name;
    private int fuel;
    private final int burnSpeed;  // a rate of burn between 1 and 10

    Terrain(String name, int fuel, int burnSpeed) {
        this.name = name;
        this.fuel = fuel;
        this.burnSpeed = burnSpeed;
    }

    // triggered when cell containing this terrain is burning
    public void burn() {
        fuel -= burnSpeed;
    }

    public int getFuel() {
        return fuel;
    }

    //[T10] defensive copying
    public abstract Terrain copy();


    @Override
    public String toString() {
        return name;
    }
}
