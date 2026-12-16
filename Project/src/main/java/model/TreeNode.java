package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/** A node whose links can only be changed within the model package. */
public final class TreeNode {
    private int value;
    private TreeNode parent;
    private final boolean binary;
    private final List<TreeNode> childSlots;

    TreeNode(int value, boolean binary) {
        this.value = value;
        this.binary = binary;
        // Binary slots keep their indices, including when one side is empty.
        this.childSlots = binary
                ? Arrays.<TreeNode>asList(null, null)
                : new ArrayList<>();
    }

    public int getValue() {
        return value;
    }

    /** Returns null for the root or for a detached subtree root. */
    public TreeNode getParent() {
        return parent;
    }

    /** Returns a read-only snapshot of occupied children in traversal order. */
    public List<TreeNode> getChildren() {
        List<TreeNode> children = new ArrayList<>(childSlots.size());
        for (TreeNode child : childSlots) {
            if (child != null) {
                children.add(child);
            }
        }
        return Collections.unmodifiableList(children);
    }

    /** Returns null for a generic node or an empty left slot. */
    public TreeNode getLeft() {
        return binary ? childSlots.get(0) : null;
    }

    /** Returns null for a generic node or an empty right slot. */
    public TreeNode getRight() {
        return binary ? childSlots.get(1) : null;
    }

    public boolean isLeaf() {
        return binary ? getLeft() == null && getRight() == null : childSlots.isEmpty();
    }

    void setValue(int value) {
        this.value = value;
    }

    void attachChild(TreeNode child) {
        Objects.requireNonNull(child, "child");
        if (child.parent != null) {
            throw new IllegalArgumentException("The child already has a parent.");
        }
        if (child == this) {
            throw new IllegalArgumentException("A node cannot be its own child.");
        }
        // Only an existing subtree can contain this node as a descendant.
        if (!child.isLeaf()) {
            for (TreeNode ancestor = parent; ancestor != null; ancestor = ancestor.parent) {
                if (ancestor == child) {
                    throw new IllegalArgumentException("Attaching this ancestor would create a cycle.");
                }
            }
        }

        if (binary) {
            int freeSlot = childSlots.indexOf(null);
            if (freeSlot < 0) {
                throw new IllegalStateException("Binary node " + value + " already has two children.");
            }
            childSlots.set(freeSlot, child);
        } else {
            childSlots.add(child);
        }
        child.parent = this;
    }

    void detachChild(TreeNode child) {
        Objects.requireNonNull(child, "child");
        int index = childSlots.indexOf(child);
        if (index < 0) {
            throw new IllegalArgumentException("The node is not a direct child of " + value + ".");
        }

        if (binary) {
            childSlots.set(index, null);
        } else {
            childSlots.remove(index);
        }
        child.parent = null;
    }

    /**
     * Deep-copies this subtree. The supplied parent is the parent link of the
     * returned root. The caller places that root in its intended slot.
     */
    TreeNode copySubtree(TreeNode parent) {
        TreeNode rootCopy = new TreeNode(value, binary);
        rootCopy.parent = parent;

        // Each original and its copy occupy matching positions in these queues.
        Deque<TreeNode> originals = new ArrayDeque<>();
        Deque<TreeNode> copies = new ArrayDeque<>();
        originals.addLast(this);
        copies.addLast(rootCopy);
        while (!originals.isEmpty()) {
            TreeNode source = originals.removeFirst();
            TreeNode target = copies.removeFirst();
            for (int index = 0; index < source.childSlots.size(); index++) {
                TreeNode child = source.childSlots.get(index);
                if (child == null) {
                    continue;
                }
                TreeNode childCopy = new TreeNode(child.value, child.binary);
                childCopy.parent = target;
                if (source.binary) {
                    target.childSlots.set(index, childCopy);
                } else {
                    target.childSlots.add(childCopy);
                }
                originals.addLast(child);
                copies.addLast(childCopy);
            }
        }
        return rootCopy;
    }
}
