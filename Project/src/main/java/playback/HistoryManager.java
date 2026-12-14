package playback;

import model.Tree;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * Manages Undo/Redo history stacks for state-changing tree operations
 * (Create, Insert, Delete, Update).
 */
public class HistoryManager {
    private static final int DEFAULT_MAX_HISTORY_SIZE = 50;

    private final Deque<TreeSnapshot> undoStack = new ArrayDeque<>();
    private final Deque<TreeSnapshot> redoStack = new ArrayDeque<>();
    private final int maxHistorySize;

    /**
     * Creates a {@code HistoryManager} with the default maximum history size.
     */
    public HistoryManager() {
        this(DEFAULT_MAX_HISTORY_SIZE);
    }

    /**
     * Creates a {@code HistoryManager} with a custom maximum history size.
     *
     * @param maxHistorySize maximum number of snapshots retained per stack
     */
    public HistoryManager(int maxHistorySize) {
        if (maxHistorySize <= 0) {
            throw new IllegalArgumentException("maxHistorySize must be positive");
        }
        this.maxHistorySize = maxHistorySize;
    }

    /**
     * Records the tree state immediately before a state-changing operation
     * and clears the redo branch.
     *
     * @param tree          the tree state before modification
     * @param operationName the name of the operation about to run
     */
    public void recordBeforeChange(Tree tree, String operationName) {
        Objects.requireNonNull(tree, "tree must not be null");
        pushWithLimit(undoStack, new TreeSnapshot(tree, operationName));
        clearRedo();
    }

    /**
     * Restores the most recent state from the undo stack and saves
     * {@code currentTree} onto the redo stack.
     *
     * @param currentTree the current tree state before undoing
     * @return the restored previous tree state
     */
    public Tree undo(Tree currentTree) {
        Objects.requireNonNull(currentTree, "currentTree must not be null");
        if (!canUndo()) {
            throw new IllegalStateException("Nothing to undo");
        }
        TreeSnapshot previous = undoStack.pop();
        pushWithLimit(redoStack, new TreeSnapshot(currentTree, previous.getOperationName()));
        return previous.restore();
    }

    /**
     * Reapplies the most recently undone state from the redo stack and saves
     * {@code currentTree} onto the undo stack.
     *
     * @param currentTree the current tree state before redoing
     * @return the restored next tree state
     */
    public Tree redo(Tree currentTree) {
        Objects.requireNonNull(currentTree, "currentTree must not be null");
        if (!canRedo()) {
            throw new IllegalStateException("Nothing to redo");
        }
        TreeSnapshot next = redoStack.pop();
        pushWithLimit(undoStack, new TreeSnapshot(currentTree, next.getOperationName()));
        return next.restore();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clearRedo() {
        redoStack.clear();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    public int getUndoCount() {
        return undoStack.size();
    }

    public int getRedoCount() {
        return redoStack.size();
    }

    private void pushWithLimit(Deque<TreeSnapshot> stack, TreeSnapshot snapshot) {
        stack.push(snapshot);
        if (stack.size() > maxHistorySize) {
            stack.removeLast();
        }
    }
}
