package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

public class Cell {

    /*
    what data does each cell need to hold?
    terrain info
    state (is burning, burned, not on fire, etc)
    a health count, before it transitions to burned

    what does each cell need to be able to do?
    - set its terrain info
    - set its state
    - decrement its health count
     */

    private Terrain terrain;

    enum FireState {
        SAFE,
        BURNING,
        BURNT
    }

    private FireState fireState;

    public Cell(Terrain terrain) {
        this.terrain = terrain;
        this.fireState = FireState.SAFE;
    }

    public void setFireState(FireState fireState) {
        this.fireState = fireState;
    }

    public FireState getFireState() {
        return fireState;
    }

    public boolean isBurntUp() {
        return fireState == FireState.BURNT;
    }

    public void update() {
        if (fireState == FireState.BURNING) {
            terrain.burn();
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
            return "B";
        }
        /*
        return switch (terrain.toString()) {
            case "Forest" -> "F";
            case "Grassland" -> "G";
            case "Urban" -> "U";
            case "Water" -> "W";
            case "Ash" -> "A";
            default -> throw new IllegalStateException("Unexpected value: " + terrain.toString()); //TODO: REPLACE WITH CUSTOM EXCEPTION
        }; OLD METHOD --> USING STRINGS HERE HAS PROBLEMS; what if string is different in the constructor? requires default

        */
        // new method uses pattern matching to check object type, cleaner and doesn't rely on accurate string representation
        // or need a default case
        return switch (terrain) {
            case Forest f -> "F";
            case Grassland g -> "G";
            case Urban u -> "U";
            case Water w -> "W";
            case Ash a -> "A";
        };
    }

    Terrain getTerrain() {
        return terrain;
    }
}