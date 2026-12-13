package ie.tus.firesim.simulation;

import ie.tus.firesim.simulation.terrain.*;

enum TerrainTypes {
    FOREST("F", "Forest"),
    URBAN("U", "Urban"),
    GRASSLAND("G", "Grassland"),
    WATER("W", "Water");    //No ASH, user cannot place it

    private final String shortCode;
    private final String displayName;

    TerrainTypes(String shortCode, String displayName) {
        this.shortCode = shortCode;
        this.displayName = displayName;
    }

    public String getShortCode() {
        return shortCode;
    }
    public String getDisplayName() {
        return displayName;
    }

    public Terrain create() {
        return switch (this) {
            case FOREST -> new Forest();
            case URBAN -> new Urban();
            case GRASSLAND -> new Grassland();
            case WATER -> new Water();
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
            output.append(t.shortCode).append(" : ").append(t.displayName);
            output.append("\n");
        }
        return output.toString();
    }

}