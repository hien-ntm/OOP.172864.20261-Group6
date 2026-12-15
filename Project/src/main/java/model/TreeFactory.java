package model;

public final class TreeFactory {
    private TreeFactory() {
    }

    public static Tree create(TreeType type) {
        return switch (type) {
            case GENERIC -> new GenericTree();
            case BINARY -> new BinaryTree();
            case BALANCED -> new BalancedTree();
            case BALANCED_BINARY -> new BalancedBinaryTree();
        };
    }
}
