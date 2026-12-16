package model;

import constraint.TreeConstraint;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** A selected tree type becomes editable when Create calls reset. */
public abstract class Tree {
    private TreeNode root;
    private final TreeType type;
    private boolean initialized;
    private Integer maxDepthDiff;
    private List<TreeConstraint> constraints = List.of();

    protected Tree(TreeType type) {
        this.type = Objects.requireNonNull(type);
    }

    public TreeType getType() {
        return type;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public Integer getMaxDepthDiff() {
        return maxDepthDiff;
    }

    public TreeNode getRoot() {
        return root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public boolean contains(int value) {
        return findNode(value) != null;
    }

    /** Returns null if the value is absent. */
    public TreeNode findNode(int value) {
        return findNode(root, value);
    }

    private static TreeNode findNode(TreeNode start, int value) {
        if (start == null) {
            return null;
        }
        Deque<TreeNode> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            TreeNode node = pending.remove();
            if (node.getValue() == value) {
                return node;
            }
            pending.addAll(node.getChildren());
        }
        return null;
    }

    public Tree copy() {
        Tree copy = TreeFactory.create(type);
        if (initialized) {
            copy.reset(maxDepthDiff);
            if (root != null) {
                copy.root = root.copySubtree(null);
            }
        }
        return copy;
    }

    /** Starts a new empty tree. Only balanced types use the depth limit. */
    public void reset(Integer maxDepthDiff) {
        if (type.isBalanced() && (maxDepthDiff == null || maxDepthDiff < 0)) {
            throw new IllegalArgumentException("A balanced tree needs a non-negative leaf depth difference.");
        }
        this.maxDepthDiff = type.isBalanced() ? maxDepthDiff : null;
        constraints = buildConstraints();
        root = null;
        initialized = true;
    }

    /** Use a null parent to insert the root. Invalid edits throw the check's message. */
    public void insertNode(Integer parentValue, int value) {
        requireValid(checkInsert(parentValue, value));
        TreeNode node = new TreeNode(value, type.isBinary());
        if (isEmpty()) {
            root = node;
        } else {
            findNode(parentValue).attachChild(node);
        }
    }

    public void removeNode(int value) {
        requireValid(checkDelete(value));
        TreeNode node = findNode(value);
        if (node == root) {
            root = null;
        } else {
            node.getParent().detachChild(node);
        }
    }

    public void updateValue(int current, int newValue) {
        requireValid(checkUpdate(current, newValue));
        findNode(current).setValue(newValue);
    }

    public Optional<String> checkInsert(Integer parentValue, int value) {
        if (!initialized) {
            return Optional.of("Create the tree before inserting a node.");
        }
        if (isEmpty()) {
            return parentValue == null ? Optional.empty() : Optional.of("The root cannot have a parent.");
        }
        if (contains(value)) {
            return Optional.of("Value " + value + " already exists.");
        }
        TreeNode parent = parentValue == null ? null : findNode(parentValue);
        if (parent == null) {
            return Optional.of("Select an existing parent.");
        }
        if (type.isBinary() && parent.getLeft() != null && parent.getRight() != null) {
            return Optional.of("Binary node " + parentValue + " already has two children.");
        }
        if (constraints.isEmpty()) {
            return Optional.empty();
        }
        TreeNode candidate = root.copySubtree(null);
        findNode(candidate, parentValue).attachChild(new TreeNode(value, type.isBinary()));
        return validateCandidate(candidate);
    }

    public Optional<String> checkDelete(int value) {
        TreeNode node = findNode(value);
        if (node == null) {
            return missingValue(value);
        }
        if (node == root || constraints.isEmpty()) {
            return Optional.empty();
        }
        // Removing the last child exposes a new leaf that can be too shallow.
        TreeNode candidate = root.copySubtree(null);
        TreeNode removed = findNode(candidate, value);
        removed.getParent().detachChild(removed);
        return validateCandidate(candidate);
    }

    public Optional<String> checkUpdate(int current, int newValue) {
        if (!contains(current)) {
            return missingValue(current);
        }
        if (newValue != current && contains(newValue)) {
            return Optional.of("Value " + newValue + " already exists.");
        }
        return Optional.empty();
    }

    private static Optional<String> missingValue(int value) {
        return Optional.of("Value " + value + " does not exist.");
    }

    private static void requireValid(Optional<String> error) {
        if (error.isPresent()) {
            throw new IllegalArgumentException(error.get());
        }
    }

    protected abstract List<TreeConstraint> buildConstraints();

    private Optional<String> validateCandidate(TreeNode candidateRoot) {
        for (TreeConstraint constraint : constraints) {
            Optional<String> error = constraint.validate(candidateRoot);
            if (error.isPresent()) {
                return error;
            }
        }
        return Optional.empty();
    }
}
