package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import model.Tree;
import model.TreeFactory;
import model.TreeType;
import org.junit.jupiter.api.Test;

class CreateOperationTest {

    @Test
    void createsNonBalancedTreesAndIgnoresK() {
        for (TreeType type : List.of(TreeType.GENERIC, TreeType.BINARY)) {
            Tree tree = TreeFactory.create(type);
            CreateOperation op = new CreateOperation(-5);

            List<ExecutionStep> steps = op.run(tree);

            assertTrue(op.isStateChanging());
            assertTrue(tree.isInitialized());
            assertTrue(tree.isEmpty());
            assertNull(tree.getMaxDepthDiff());
            assertEquals(2, steps.size());
            assertTrue(steps.get(steps.size() - 1).getTreeState().isEmpty());
        }
    }

    @Test
    void createsBalancedTreesWithZeroOneAndLargeK() {
        for (TreeType type : List.of(TreeType.BALANCED, TreeType.BALANCED_BINARY)) {
            for (int k : List.of(0, 1, 50)) {
                Tree tree = TreeFactory.create(type);
                CreateOperation op = new CreateOperation(k);

                List<ExecutionStep> steps = op.run(tree);

                assertTrue(tree.isInitialized());
                assertTrue(tree.isEmpty());
                assertEquals(k, tree.getMaxDepthDiff());
                assertEquals(3, steps.size());
                assertEquals(k, steps.get(steps.size() - 1).getTreeState().getMaxDepthDiff());
            }
        }
    }

    @Test
    void rejectsMissingOrNegativeKForBalancedTreesWithoutMutatingExistingTree() {
        for (TreeType type : List.of(TreeType.BALANCED, TreeType.BALANCED_BINARY)) {
            Tree tree = TreeFactory.create(type);
            tree.reset(2);
            tree.insertNode(null, 10);

            assertThrows(OperationException.class, () -> new CreateOperation(null).run(tree));
            assertThrows(OperationException.class, () -> new CreateOperation(-1).run(tree));

            assertFalse(tree.isEmpty());
            assertTrue(tree.contains(10));
            assertEquals(2, tree.getMaxDepthDiff());
        }
    }

    @Test
    void resettingNonEmptyTreeClearsNodes() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);

        List<ExecutionStep> steps = new CreateOperation(null).run(tree);

        assertTrue(tree.isEmpty());
        assertFalse(tree.contains(1));
        assertTrue(steps.get(steps.size() - 1).getTreeState().isEmpty());
    }
}
