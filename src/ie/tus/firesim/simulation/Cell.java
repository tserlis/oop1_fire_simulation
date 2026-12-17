package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

public class Cell {

    private Terrain terrain;

    //[T5] enums
    enum FireState {
        SAFE,
        BURNING,
        BURNT
    }

    //[T1] encapsulation of FireState
    private FireState fireState;

    public Cell(Terrain terrain) {
        this.terrain = terrain;
        this.fireState = FireState.SAFE;
    }

    private void setFireState(FireState fireState) {
        this.fireState = fireState;
    }

    public boolean isSafe() {
        return this.fireState == FireState.SAFE;
    }

    public boolean isBurntUp() {
        return fireState == FireState.BURNT;
    }

    public void update() {
        if (fireState == FireState.BURNING) {
            terrain.burn();     //[F5] [T1] overriding, polymorphism
            if (terrain.getFuel() <= 0) {
                setFireState(FireState.BURNT);
                terrain = new Ash();
            }
        }
    }

    public void ignite() {
        setFireState(FireState.BURNING);
    }

    @Override
    public String toString() {
        if  (fireState == FireState.BURNING) {
            return "*";
        }
        /*
        return switch (terrain.toString()) {
            case "Forest" -> "F";
            case "Grassland" -> "G";
            case "Urban" -> "U";
            case "Water" -> "W";
            case "Ash" -> "A";
            default -> throw new IllegalStateException("Unexpected value: " + terrain.toString());
        }; OLD METHOD --> USING STRINGS HERE HAS PROBLEMS; what if string is different in the constructor? requires default

        */
        // [T5] Switch expressions & Pattern matching using a sealed class --
        // new method uses pattern matching to check object type, cleaner and doesn't rely on accurate string representation
        // or need a default case, uses some ASCII to represent the different types
        return switch (terrain) {
            case Forest _ -> "T";
            case Grassland _ -> ",";
            case Urban _ -> "#";
            case Water _ -> "~";
            case Ash _ -> ".";
        };
    }

    Terrain getTerrain() {
        return terrain;
    }
}