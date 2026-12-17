package ie.tus.firesim.simulation;

public enum WindDir {
    NORTH(-1, 0, "N"),
    NORTH_EAST(-1, 1, "NE"),
    EAST(0, 1, "E"),
    SOUTH_EAST(1, 1, "SE"),
    SOUTH(1, 0, "S"),
    SOUTH_WEST(1, -1, "SW"),
    WEST(0, -1, "W"),
    NORTH_WEST(-1, -1, "NW");

    private final int rowOffset, colOffset;

    private final String shortCode;

    WindDir(int rowOffset, int colOffset, String shortCode) {
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
        this.shortCode = shortCode;
    }

    // Cosine of angle between wind dir and spread dir
    // 1.0 -> spreading downwind, 0 = sideways, -1 = directly upwind
    // [F3] Downwind spread is more likely, upwind less likely
    public double alignmentWith(int spreadRow, int spreadCol) {
        double dot = rowOffset * spreadRow + colOffset * spreadCol;
        double windLength = Math.hypot(rowOffset, colOffset);
        double spreadLength = Math.hypot(spreadRow, spreadCol);
        return dot / (windLength * spreadLength);
    }

    //[T8] unchecked exceptions
    public static WindDir windDirLookup(String code) {
        code = code.trim().toUpperCase();
        for (WindDir wd : WindDir.values()) {
            if (wd.shortCode.equals(code)) {
                return wd;
            }
        }
        throw new IllegalArgumentException("Invalid Wind Dir: " + code);
    }

    public String getShortCode() {
        return this.shortCode;
    }
}
