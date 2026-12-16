package model;

/** Tree variants offered by the main menu. */
public enum TreeType {
    GENERIC(false, false),
    BINARY(true, false),
    BALANCED(false, true),
    BALANCED_BINARY(true, true);

    private final boolean binary;
    private final boolean balanced;

    TreeType(boolean binary, boolean balanced) {
        this.binary = binary;
        this.balanced = balanced;
    }

    public boolean isBinary() {
        return binary;
    }

    public boolean isBalanced() {
        return balanced;
    }
}
