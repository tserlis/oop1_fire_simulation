package ie.tus.firesim.simulation;

public enum WindDir {
    NORTH(-1, 0),
    NORTH_EAST(-1, 1),
    EAST(0, 1),
    SOUTH_EAST(1, 1),
    SOUTH(1, 0),
    SOUTH_WEST(1, -1),
    WEST(0, -1),
    NORTH_WEST(-1, -1);

    private final int rowOffset, colOffset;

    WindDir(int rowOffset, int colOffset) {
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
    }

    public int getRowOffset() {
        return rowOffset;
    }

    public int getColOffset() {
        return colOffset;
    }

    // Cosine of angle between wind dir and spread dir
    // 1.0 -> spreading downwind, 0 = sideways, -1 = directly upwind
    public double alignmentWith(int spreadRow, int spreadCol) {
        double dot = rowOffset * spreadRow + colOffset * spreadCol;
        double windLength = Math.hypot(rowOffset, colOffset);
        double spreadLength = Math.hypot(spreadRow, spreadCol);
        return dot / (windLength * spreadLength);
    }
}
