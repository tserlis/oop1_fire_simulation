package ie.tus.firesim.simulation.terrain;

public sealed abstract class Terrain permits Ash, Urban, Water, Grassland, Forest {
    String name;
    int fuel;
    int burnSpeed;  // a rate of burn between 1 and 10

    public abstract boolean canBurn();

    /**
     * SpreadChance is the chance that this piece of terrain has of spreading flames to a neighbouring piece of terrain
     * given as a score between 0 - 100
     * @return double spreadChance
     */
    public abstract double getSpreadChance();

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


    @Override
    public String toString() {
        return name;
    }
}
