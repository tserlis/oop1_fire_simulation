package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.Terrain;

import java.util.ArrayList;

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

    private char cell = 'x';

    private Terrain terrain;

    private enum FireStates {
        SAFE,
        BURNING,
        BURNT
    };

    FireStates burnState;

    private double health;

    ArrayList<Cell> neighbours;

    public Cell(Terrain terrain) {
        burnState = state.SAFE;
        this.terrain = terrain;
        health = 100;
    }

    public char getCell() {
        return cell;
    }

    private void setState(FireStates newState) {
        burnState = newState;
    }


    public void update() {
        if (burnState == FireStates.BURNING) {
            health -= 10;
            if (health <= 0) {
                setState(FireStates.BURNT);
            }

        }
    }
}