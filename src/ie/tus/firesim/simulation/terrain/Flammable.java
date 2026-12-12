package ie.tus.firesim.simulation.terrain;

public sealed interface Flammable permits Forest, Grassland, Urban {


    public double getSpreadChance();
}
