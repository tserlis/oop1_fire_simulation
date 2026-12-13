package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

enum TerrainTypes {
    FOREST("F", "Forest"),
    URBAN("U", "Urban"),
    GRASSLAND("G", "Grassland"),
    WATER("W", "Water");    //No ASH, user cannot place it

    private final String shortCode;
    private final String longCode;

    TerrainTypes(String shortCode, String longCode) {
        this.shortCode = shortCode;
        this.longCode = longCode;
    }

    public String getShortCode() {
        return shortCode;
    }
    public String getLongCode() {
        return longCode;
    }

    public Terrain create() {
        return switch (this) {
            case FOREST: yield new Forest();
            case URBAN: yield new Urban();
            case GRASSLAND: yield new Grassland();
            case WATER: yield new Water();
        };
    }

    //Converts user input into a terrain type
    public static TerrainTypes fromCode(String input) {
        input = input.trim().toUpperCase();
        for (TerrainTypes t : TerrainTypes.values()) {
            if (t.shortCode.equals(input)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown Terrain Type: " + input);
    }

    //Lists available options to user
    public static String options() {
        StringBuilder output = new StringBuilder();
        for (TerrainTypes t : TerrainTypes.values()) {
            output.append(t.shortCode).append(" : ").append(t.longCode);
            output.append("\n");
        }
        return output.toString();
    }

};
