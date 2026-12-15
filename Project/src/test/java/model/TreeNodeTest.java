package model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TreeNodeTest {
    public static void main(String[] args) {
        TreeNodeTest suite = new TreeNodeTest();
        suite.testBinaryRemovalKeepsRightSlotAndParentLinks();
        suite.testGenericChildrenFollowInsertionOrder();
        suite.testChildListsAreReadOnlySnapshots();
        suite.testRejectedLinksLeaveTheTreeIntact();
        suite.testSubtreeCopyPreservesSlotsAndRebuildsParentLinks();
        suite.testTreeTypesExposeTheirTwoFlags();
        System.out.println("PASS: All 6 model tests passed.");
    }

    public void testBinaryRemovalKeepsRightSlotAndParentLinks() {
        TreeNode root = new TreeNode(10, true);
        TreeNode left = new TreeNode(20, true);
        TreeNode right = new TreeNode(30, true);
        root.attachChild(left);
        root.attachChild(right);

        check(root.getLeft() == left && root.getRight() == right, "Initial binary slots");
        check(left.getParent() == root && right.getParent() == root, "Initial parents");
        check(root.getChildren().equals(Arrays.asList(left, right)), "Initial traversal order");

        root.detachChild(left);
        check(root.getParent() == null, "Root has no parent");
        check(left.getParent() == null, "Detached node 20 has no parent");
        check(right.getParent() == root, "Node 30 still has parent 10");
        check(root.getLeft() == null, "Left slot is vacant");
        check(root.getRight() == right, "Node 30 remains in the right slot");
        check(root.getChildren().equals(Collections.singletonList(right)), "Only 30 is traversed");
        check(!root.isLeaf() && right.isLeaf(), "One occupied slot makes 10 a non-leaf");

        TreeNode replacement = new TreeNode(40, true);
        root.attachChild(replacement);
        check(root.getLeft() == replacement && root.getRight() == right, "Reuse the left slot");
        check(root.getChildren().equals(Arrays.asList(replacement, right)), "Traverse 40 then 30");
    }

    public void testGenericChildrenFollowInsertionOrder() {
        TreeNode root = new TreeNode(10, false);
        TreeNode first = new TreeNode(30, false);
        TreeNode second = new TreeNode(20, false);
        TreeNode third = new TreeNode(5, false);
        root.attachChild(first);
        root.attachChild(second);
        root.attachChild(third);
        check(root.getChildren().equals(Arrays.asList(first, second, third)), "Insertion order");
        root.detachChild(second);
        root.attachChild(second);
        check(root.getChildren().equals(Arrays.asList(first, third, second)), "Reattach at the end");
        check(root.getLeft() == null && root.getRight() == null, "Generic nodes have no fixed sides");
    }

    public void testChildListsAreReadOnlySnapshots() {
        TreeNode root = new TreeNode(10, false);
        TreeNode child = new TreeNode(20, false);
        root.attachChild(child);
        List<TreeNode> children = root.getChildren();
        expectException(UnsupportedOperationException.class, children::clear);
        check(child.getParent() == root, "An attempted list edit preserves the parent");
        root.detachChild(child);
        check(children.equals(Collections.singletonList(child)), "Earlier snapshot is stable");
        check(root.getChildren().isEmpty() && root.isLeaf(), "Detached last child");
    }

    public void testRejectedLinksLeaveTheTreeIntact() {
        TreeNode root = new TreeNode(10, true);
        TreeNode left = new TreeNode(20, true);
        TreeNode right = new TreeNode(30, true);
        TreeNode extra = new TreeNode(40, true);
        root.attachChild(left);
        root.attachChild(right);
        expectException(IllegalStateException.class, () -> root.attachChild(extra));
        expectException(IllegalArgumentException.class, () -> extra.attachChild(right));
        expectException(IllegalArgumentException.class, () -> left.attachChild(root));
        expectException(IllegalArgumentException.class, () -> extra.attachChild(extra));
        expectException(IllegalArgumentException.class, () -> root.detachChild(extra));
        check(root.getLeft() == left && root.getRight() == right, "Original slots preserved");
        check(root.getParent() == null && extra.getParent() == null, "No partial attachment");
        check(left.getParent() == root && right.getParent() == root, "Parent links preserved");
    }

    public void testSubtreeCopyPreservesSlotsAndRebuildsParentLinks() {
        TreeNode root = new TreeNode(10, true);
        TreeNode left = new TreeNode(20, true);
        TreeNode right = new TreeNode(30, true);
        TreeNode grandchild = new TreeNode(50, true);
        root.attachChild(left);
        root.attachChild(right);
        right.attachChild(grandchild);
        root.detachChild(left);

        TreeNode copy = root.copySubtree(null);
        TreeNode copiedRight = copy.getRight();
        check(copy != root && copy.getValue() == 10 && copy.getParent() == null, "Independent root");
        check(copy.getLeft() == null && copiedRight != right && copiedRight.getValue() == 30,
                "Right-only branch survives the copy");
        check(copiedRight.getParent() == copy, "Parent points inside the copy");
        TreeNode copiedGrandchild = copiedRight.getLeft();
        check(copiedGrandchild != grandchild && copiedGrandchild.getParent() == copiedRight,
                "Grandchild is also independent");
        copiedRight.setValue(99);
        right.detachChild(grandchild);
        check(right.getValue() == 30 && copiedRight.getValue() == 99, "Independent values");
        check(copiedRight.getLeft() == copiedGrandchild && right.isLeaf(), "Independent links");
    }

    public void testTreeTypesExposeTheirTwoFlags() {
        check(!TreeType.GENERIC.isBinary() && !TreeType.GENERIC.isBalanced(), "GENERIC");
        check(TreeType.BINARY.isBinary() && !TreeType.BINARY.isBalanced(), "BINARY");
        check(!TreeType.BALANCED.isBinary() && TreeType.BALANCED.isBalanced(), "BALANCED");
        check(TreeType.BALANCED_BINARY.isBinary() && TreeType.BALANCED_BINARY.isBalanced(),
                "BALANCED_BINARY");
    }

    private static void check(boolean passed, String message) {
        if (!passed) {
            throw new AssertionError(message);
        }
    }

    private static void expectException(Class<? extends RuntimeException> type, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw new AssertionError("Expected " + type.getSimpleName() + ", got " + ex, ex);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
