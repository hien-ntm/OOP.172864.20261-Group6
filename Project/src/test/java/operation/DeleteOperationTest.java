package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeFactory;
import model.TreeType;
import org.junit.jupiter.api.Test;

class DeleteOperationTest {

    private static Tree sampleTree() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);
        tree.insertNode(2, 4);
        tree.insertNode(2, 5);
        return tree;
    }

    @Test
    void deletesLeafAndInternalSubtree() {
        Tree tree = sampleTree();

        new DeleteOperation(3).run(tree);
        assertFalse(tree.contains(3));
        assertTrue(tree.contains(1) && tree.contains(2));

        List<ExecutionStep> steps = new DeleteOperation(2).run(tree);
        assertFalse(tree.contains(2));
        assertFalse(tree.contains(4));
        assertFalse(tree.contains(5));
        assertTrue(tree.contains(1));

        ExecutionStep markedStep = steps.stream()
                .filter(s -> s.getHighlightType() == HighlightType.REMOVED)
                .findFirst()
                .orElseThrow();
        assertEquals(Set.of(2, 4, 5), markedStep.getHighlightedValues());
    }

    @Test
    void deletingRootEmptiesTree() {
        Tree tree = sampleTree();
        DeleteOperation op = new DeleteOperation(1);
        List<ExecutionStep> steps = op.run(tree);

        assertTrue(op.isStateChanging());
        assertTrue(tree.isEmpty());
        assertTrue(steps.get(steps.size() - 1).getTreeState().isEmpty());
    }

    @Test
    void rejectsEmptyTreeMissingValueAndBalanceViolation() {
        Tree empty = TreeFactory.create(TreeType.GENERIC);
        empty.reset(null);
        assertThrows(OperationException.class, () -> new DeleteOperation(1).run(empty));

        Tree tree = sampleTree();
        assertThrows(OperationException.class, () -> new DeleteOperation(99).run(tree));

        // Balanced k = 0: root 1 -> children 2, 3 -> child 4 under 2? Wait:
        // With k = 1: 1 -> 2, 3; 2 -> 4, 5; 4 -> 6 (leaves: 6 at depth 3, 5 at depth 2, 3 at depth 1? diff 2 > 1).
        // Valid k = 1 tree: 1 -> 2, 3; 2 -> 4; 3 -> 5; 4 -> 6 (leaves: 6 at depth 3, 5 at depth 2 -> diff 1 <= 1).
        // Deleting 5 makes 3 a leaf at depth 1 while 6 is at depth 3 -> diff 2 > 1 (rejected).
        Tree balanced = TreeFactory.create(TreeType.BALANCED);
        balanced.reset(1);
        balanced.insertNode(null, 1);
        balanced.insertNode(1, 2);
        balanced.insertNode(1, 3);
        balanced.insertNode(2, 4);
        balanced.insertNode(3, 5);
        balanced.insertNode(4, 6);

        assertThrows(OperationException.class, () -> new DeleteOperation(5).run(balanced));
        assertTrue(balanced.contains(5));
    }
}
