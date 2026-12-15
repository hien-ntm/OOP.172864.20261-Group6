package model;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TreeTest {
    public static void main(String[] args) {
        TreeTest suite = new TreeTest();
        List<Runnable> tests = List.of(
                suite::testFactoryCreatesFourIndependentTypes,
                suite::testResetValidatesBeforeClearing,
                suite::testInvalidInputsLeaveOriginalNodesIntact,
                suite::testGenericEditsPreserveOrderAndNodeIdentity,
                suite::testBinaryEditsPreserveSlots,
                suite::testBalancedInsertChecksAllLeaves,
                suite::testBalancedDeleteChecksNewLeaves,
                suite::testCopyPreservesConfigurationStructureAndSlots);
        tests.forEach(Runnable::run);
        System.out.println("PASS: All " + tests.size() + " tree tests passed.");
    }

    public void testFactoryCreatesFourIndependentTypes() {
        Map<TreeType, Class<?>> classes = Map.of(
                TreeType.GENERIC, GenericTree.class, TreeType.BINARY, BinaryTree.class,
                TreeType.BALANCED, BalancedTree.class, TreeType.BALANCED_BINARY, BalancedBinaryTree.class);
        for (TreeType type : TreeType.values()) {
            Tree tree = TreeFactory.create(type);
            Tree freshCopy = tree.copy();
            check(tree.getType() == type && tree.getClass() == classes.get(type), "Factory mapping");
            check(tree.isEmpty() && !tree.isInitialized() && tree.getRoot() == null, "New tree");
            check(freshCopy != tree && freshCopy.getClass() == tree.getClass()
                    && !freshCopy.isInitialized() && freshCopy.getMaxDepthDiff() == null, "Copy before Create");
            reject(tree.checkInsert(null, 5), () -> tree.insertNode(null, 5));
            tree.reset(type.isBalanced() ? 0 : null);
            Tree emptyCopy = tree.copy();
            check(emptyCopy.isEmpty() && emptyCopy.isInitialized(), "Copy after Create");
            reject(tree.checkInsert(99, 5), () -> tree.insertNode(99, 5));
            check(tree.checkInsert(null, 5).isEmpty() && tree.isEmpty(), "Root preview is pure");
            tree.insertNode(null, 5);
            check(tree.getRoot().getValue() == 5 && tree.getRoot().getParent() == null, "First insert");
            check(emptyCopy.isEmpty() && !freshCopy.isInitialized(), "Other snapshots are independent");
            check(!TreeFactory.create(type).isInitialized(), "Factory creates a new instance");
            tree.removeNode(5);
            check(tree.isEmpty() && tree.isInitialized(), "Deleting the root preserves initialization");
            tree.insertNode(null, 6);
            check(tree.contains(6) && !tree.contains(5), "Can insert another root");
        }
    }

    public void testResetValidatesBeforeClearing() {
        for (Tree tree : List.of(new BalancedTree(), new BalancedBinaryTree())) {
            tree.reset(2);
            tree.insertNode(null, 5);
            TreeNode root = tree.getRoot();
            for (Integer invalid : new Integer[] {null, -1}) {
                try {
                    tree.reset(invalid);
                    throw new AssertionError("Expected invalid k to be rejected");
                } catch (IllegalArgumentException expected) {
                    check(tree.getRoot() == root && tree.getMaxDepthDiff() == 2 && tree.isInitialized(),
                            "Invalid reset preserves root and configuration");
                }
            }
            tree.reset(0);
            check(tree.getMaxDepthDiff() == 0 && tree.isEmpty() && tree.isInitialized(), "Reset replaces k");
        }
        Tree generic = new GenericTree();
        generic.reset(5);
        check(generic.getMaxDepthDiff() == null, "An unbalanced type has no depth limit");
    }

    public void testInvalidInputsLeaveOriginalNodesIntact() {
        for (TreeType type : TreeType.values()) {
            Tree tree = TreeFactory.create(type);
            tree.reset(type.isBalanced() ? 1 : null);
            tree.insertNode(null, 10);
            tree.insertNode(10, 20);
            tree.insertNode(20, 30);
            TreeNode root = tree.getRoot();
            TreeNode child = tree.findNode(20);
            TreeNode leaf = tree.findNode(30);
            reject(tree.checkInsert(10, 30), () -> tree.insertNode(10, 30));
            reject(tree.checkInsert(999, 40), () -> tree.insertNode(999, 40));
            reject(tree.checkInsert(null, 40), () -> tree.insertNode(null, 40));
            reject(tree.checkDelete(999), () -> tree.removeNode(999));
            reject(tree.checkUpdate(999, 40), () -> tree.updateValue(999, 40));
            reject(tree.checkUpdate(20, 30), () -> tree.updateValue(20, 30));
            check(tree.getRoot() == root && root.getChildren().equals(List.of(child)), "Same root and child");
            check(child.getChildren().equals(List.of(leaf)) && leaf.getParent() == child, "Same subtree");
            check(child.getParent() == root && tree.findNode(20) == child && !tree.contains(40), "Same values");
        }
    }

    public void testGenericEditsPreserveOrderAndNodeIdentity() {
        Tree tree = new GenericTree();
        tree.reset(null);
        tree.insertNode(null, 5);
        tree.insertNode(5, 30);
        tree.insertNode(5, -7);
        tree.insertNode(5, 0);
        tree.insertNode(-7, 11);
        TreeNode first = tree.findNode(30);
        TreeNode middle = tree.findNode(-7);
        TreeNode last = tree.findNode(0);
        TreeNode leaf = tree.findNode(11);
        check(tree.checkUpdate(-7, 8).isEmpty() && middle.getValue() == -7, "Update preview is pure");
        tree.updateValue(-7, 8);
        check(tree.findNode(-7) == null && tree.findNode(8) == middle, "Update keeps node identity");
        check(tree.getRoot().getChildren().equals(List.of(first, middle, last)), "Insertion order after update");
        check(leaf.getParent() == middle && middle.getParent() == tree.getRoot(), "Links after update");
        check(tree.checkUpdate(8, 8).isEmpty(), "Updating a node to its current value is valid");
        tree.updateValue(8, 8);
        check(tree.checkDelete(8).isEmpty() && tree.findNode(11) == leaf, "Delete preview is pure");
        tree.removeNode(8);
        check(tree.getRoot().getChildren().equals(List.of(first, last)), "Remaining sibling order");
        check(!tree.contains(8) && !tree.contains(11) && middle.getParent() == null, "Whole subtree removed");
    }

    public void testBinaryEditsPreserveSlots() {
        for (Tree tree : List.of(new BinaryTree(), new BalancedBinaryTree())) {
            tree.reset(tree.getType().isBalanced() ? 0 : null);
            tree.insertNode(null, 10);
            tree.insertNode(10, 50);
            tree.insertNode(10, -3);
            TreeNode root = tree.getRoot();
            TreeNode left = tree.findNode(50);
            TreeNode right = tree.findNode(-3);
            reject(tree.checkInsert(10, 20), () -> tree.insertNode(10, 20));
            check(root.getLeft() == left && root.getRight() == right, "Full parent rejects third child");
            tree.removeNode(50);
            check(root.getLeft() == null && root.getRight() == right, "Right stays on the right");
            check(root.getChildren().equals(List.of(right)), "Traversal skips empty slots");
            check(tree.checkInsert(10, 99).isEmpty() && root.getLeft() == null, "Preview keeps slot free");
            tree.insertNode(10, 99);
            check(root.getLeft().getValue() == 99 && root.getRight() == right, "Reuse left slot first");
        }
    }

    public void testBalancedInsertChecksAllLeaves() {
        for (Tree tree : List.of(new BalancedTree(), new BalancedBinaryTree())) {
            tree.reset(1);
            tree.insertNode(null, 10);
            tree.insertNode(10, 20);
            tree.insertNode(10, 30);
            TreeNode shallow = tree.findNode(30);
            check(tree.checkInsert(20, 40).isEmpty() && tree.findNode(20).isLeaf(), "Difference equal to k");
            tree.insertNode(20, 40);
            TreeNode deep = tree.findNode(40);
            reject(tree.checkInsert(40, 50), () -> tree.insertNode(40, 50));
            check(tree.findNode(40) == deep && deep.isLeaf() && !tree.contains(50), "Rejected deep leaf");
            check(tree.findNode(30) == shallow && shallow.isLeaf(), "Opposite branch remains intact");
            tree.reset(0);
            tree.insertNode(null, 1);
            tree.insertNode(1, 2);
            tree.insertNode(2, 3);
            reject(tree.checkInsert(1, 4), () -> tree.insertNode(1, 4));
            tree.insertNode(2, 4);
            check(tree.contains(3) && tree.contains(4), "Equal depths pass at k = 0");
        }
    }

    public void testBalancedDeleteChecksNewLeaves() {
        for (Tree tree : List.of(new BalancedTree(), new BalancedBinaryTree())) {
            tree.reset(1);
            tree.insertNode(null, 1);
            tree.insertNode(1, 2);
            tree.insertNode(1, 3);
            tree.insertNode(2, 4);
            tree.insertNode(3, 5);
            tree.insertNode(5, 6);
            TreeNode parent = tree.findNode(2);
            TreeNode leaf = tree.findNode(4);
            reject(tree.checkDelete(4), () -> tree.removeNode(4));
            check(leaf.getParent() == parent && parent.getChildren().equals(List.of(leaf)), "Deletion rolled back");
            check(tree.contains(6), "Deep branch preserved");
            tree.removeNode(2);
            check(!tree.contains(4) && tree.findNode(6).isLeaf(), "Removing the whole branch leaves one leaf");
        }
    }

    public void testCopyPreservesConfigurationStructureAndSlots() {
        for (TreeType type : TreeType.values()) {
            Tree source = TreeFactory.create(type);
            source.reset(type.isBalanced() ? 1 : null);
            source.insertNode(null, 1);
            source.insertNode(1, 2);
            source.insertNode(1, 3);
            source.insertNode(3, 4);
            source.removeNode(2);
            Tree copy = source.copy();
            TreeNode root = copy.getRoot();
            TreeNode branch = copy.findNode(3);
            TreeNode leaf = copy.findNode(4);
            check(copy.getClass() == source.getClass() && copy.isInitialized(), "Copied variant and state");
            check(root != source.getRoot() && root.getParent() == null && root.getChildren().equals(List.of(branch)),
                    "Independent root");
            check(branch != source.findNode(3) && leaf != source.findNode(4)
                    && branch.getParent() == root && leaf.getParent() == branch, "Copied parent links");
            if (type.isBinary()) {
                check(root.getLeft() == null && root.getRight() == branch, "Right-only slot in copy");
            }
            copy.updateValue(4, 40);
            source.removeNode(3);
            check(source.findNode(40) == null && copy.findNode(40) == leaf && !root.isLeaf(), "Independent edits");
            source.reset(type.isBalanced() ? 0 : null);
            copy.insertNode(1, 5);
            if (type.isBalanced()) {
                check(copy.getMaxDepthDiff() == 1, "Copied k survives resetting original");
                reject(copy.checkInsert(40, 6), () -> copy.insertNode(40, 6));
            } else {
                check(copy.getMaxDepthDiff() == null, "No k on unbalanced copy");
            }
            check(source.isEmpty(), "Original does not acquire nodes added to copy");
        }
    }

    private static void reject(Optional<String> error, Runnable edit) {
        check(error.isPresent() && !error.get().isBlank(), "Preview supplies a rejection reason");
        try {
            edit.run();
        } catch (IllegalArgumentException expected) {
            check(error.get().equals(expected.getMessage()), "Edit reports the preview's reason");
            return;
        }
        throw new AssertionError("Edit accepted despite failed preview");
    }

    private static void check(boolean passed, String message) {
        if (!passed) {
            throw new AssertionError(message);
        }
    }
}
