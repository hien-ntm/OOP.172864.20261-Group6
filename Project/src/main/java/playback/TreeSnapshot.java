package playback;

import model.Tree;

import java.util.Objects;

/**
 * Immutable memento storing a deep copy of a {@link Tree} at a point in time.
 */
public class TreeSnapshot {
    private final Tree treeCopy;
    private final String operationName;
    private final long timestamp;

    /**
     * Captures a snapshot of {@code tree} without an operation label.
     *
     * @param tree the tree to snapshot
     */
    public TreeSnapshot(Tree tree) {
        this(tree, "");
    }

    /**
     * Captures a snapshot of {@code tree} associated with {@code operationName}.
     *
     * @param tree          the tree to snapshot
     * @param operationName the name of the state-changing operation
     */
    public TreeSnapshot(Tree tree, String operationName) {
        Objects.requireNonNull(tree, "tree must not be null");
        this.treeCopy = Objects.requireNonNull(tree.copy(), "tree.copy() must not return null");
        this.operationName = operationName == null ? "" : operationName;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Returns an independent copy of the stored tree state.
     *
     * @return a restored {@link Tree} copy
     */
    public Tree restore() {
        return Objects.requireNonNull(treeCopy.copy(), "tree.copy() must not return null");
    }

    public String getOperationName() {
        return operationName;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
