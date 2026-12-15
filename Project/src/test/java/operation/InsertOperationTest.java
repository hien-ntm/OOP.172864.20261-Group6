package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeFactory;
import model.TreeNode;
import model.TreeType;
import org.junit.jupiter.api.Test;

class InsertOperationTest {

    @Test
    void insertsRootWhenEmptyAndRejectsNonNullParent() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);

        assertThrows(OperationException.class, () -> new InsertOperation(1, 10).run(tree));
        assertTrue(tree.isEmpty());

        InsertOperation op = new InsertOperation(null, 10);
        List<ExecutionStep> steps = op.run(tree);

        assertTrue(op.isStateChanging());
        assertEquals(10, tree.getRoot().getValue());
        assertEquals(2, steps.size());
        assertEquals(HighlightType.NEW_NODE, steps.get(1).getHighlightType());
        assertEquals(Set.of(10), steps.get(1).getHighlightedValues());
    }

    @Test
    void binaryTreeAssignsLeftThenRightAndRejectsThirdChild() {
        Tree tree = TreeFactory.create(TreeType.BINARY);
        tree.reset(null);
        new InsertOperation(null, 1).run(tree);
        new InsertOperation(1, 2).run(tree);
        new InsertOperation(1, 3).run(tree);

        TreeNode root = tree.getRoot();
        assertEquals(2, root.getLeft().getValue());
        assertEquals(3, root.getRight().getValue());

        assertThrows(OperationException.class, () -> new InsertOperation(1, 4).run(tree));
        assertFalse(tree.contains(4));
    }

    @Test
    void rejectsDuplicateValueMissingParentAndUninitializedTree() {
        Tree uninit = TreeFactory.create(TreeType.GENERIC);
        assertThrows(OperationException.class, () -> new InsertOperation(null, 1).run(uninit));

        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        new InsertOperation(null, 1).run(tree);
        new InsertOperation(1, 2).run(tree);

        assertThrows(OperationException.class, () -> new InsertOperation(1, 2).run(tree));
        assertThrows(OperationException.class, () -> new InsertOperation(99, 3).run(tree));
        assertFalse(tree.contains(3));
    }

    @Test
    void balancedAndBalancedBinaryEnforceMaxDepthDifference() {
        // Balanced tree with k = 0: leaves at depth 1 (nodes 2 and 3).
        // Adding child 4 under 2 gives leaves at depths 2 and 1 -> diff 1 > 0 (rejected).
        Tree balanced = TreeFactory.create(TreeType.BALANCED);
        balanced.reset(0);
        new InsertOperation(null, 1).run(balanced);
        new InsertOperation(1, 2).run(balanced);
        new InsertOperation(1, 3).run(balanced);

        assertThrows(OperationException.class, () -> new InsertOperation(2, 4).run(balanced));
        assertFalse(balanced.contains(4));

        // Balanced binary with k = 1 allows depth diff of 1
        Tree balBin = TreeFactory.create(TreeType.BALANCED_BINARY);
        balBin.reset(1);
        new InsertOperation(null, 1).run(balBin);
        new InsertOperation(1, 2).run(balBin);
        new InsertOperation(1, 3).run(balBin);
        new InsertOperation(2, 4).run(balBin);
        assertTrue(balBin.contains(4));
        assertThrows(OperationException.class, () -> new InsertOperation(4, 5).run(balBin));
        assertFalse(balBin.contains(5));
    }
}
