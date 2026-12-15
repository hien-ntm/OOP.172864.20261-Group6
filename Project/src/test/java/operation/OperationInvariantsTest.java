package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import model.Tree;
import model.TreeFactory;
import model.TreeNode;
import model.TreeType;
import org.junit.jupiter.api.Test;
import traversal.BFSTraversal;
import traversal.DFSTraversal;

class OperationInvariantsTest {

    private static Tree buildSampleTree() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);
        tree.insertNode(2, 4);
        return tree;
    }

    private static boolean sameStructure(TreeNode a, TreeNode b) {
        if (a == null || b == null) {
            return a == b;
        }
        if (a.getValue() != b.getValue() || a.getChildren().size() != b.getChildren().size()) {
            return false;
        }
        for (int i = 0; i < a.getChildren().size(); i++) {
            if (!sameStructure(a.getChildren().get(i), b.getChildren().get(i))) {
                return false;
            }
        }
        return true;
    }

    private static void assertValidSteps(Operation op, Tree tree, List<ExecutionStep> steps) {
        assertFalse(steps.isEmpty(), op.getName() + " should emit at least one step");
        int maxLine = op.getPseudoCode().size() - 1;
        for (ExecutionStep step : steps) {
            assertTrue(step.getLineNumber() >= 0 && step.getLineNumber() <= maxLine,
                    op.getName() + " line out of bounds: " + step.getLineNumber());
            assertNotNull(step.getTreeState());
            assertNotNull(step.getMessage());
            assertFalse(step.getMessage().isBlank());
        }
        Tree lastSnapshot = steps.get(steps.size() - 1).getTreeState();
        assertTrue(sameStructure(tree.getRoot(), lastSnapshot.getRoot()),
                op.getName() + " final snapshot must match live tree");
    }

    @Test
    void allSixOperationsSatisfyStepLineSnapshotAndStateChangingInvariants() {
        List<Operation> stateChanging = List.of(
                new CreateOperation(null),
                new InsertOperation(1, 99),
                new UpdateOperation(2, 22),
                new DeleteOperation(2)
        );
        for (Operation op : stateChanging) {
            assertTrue(op.isStateChanging());
            Tree tree = buildSampleTree();
            List<ExecutionStep> steps = op.run(tree);
            assertValidSteps(op, tree, steps);

            // Mutate live tree afterwards and verify snapshots stay independent
            Tree snapshotBeforeMutation = steps.get(0).getTreeState().copy();
            tree.reset(null);
            tree.insertNode(null, 999);
            assertTrue(sameStructure(snapshotBeforeMutation.getRoot(),
                    steps.get(0).getTreeState().getRoot()));
        }

        List<Operation> readOnly = List.of(
                new TraverseOperation(new DFSTraversal()),
                new TraverseOperation(new BFSTraversal()),
                new SearchOperation(4, new DFSTraversal()),
                new SearchOperation(777, new BFSTraversal())
        );
        for (Operation op : readOnly) {
            assertFalse(op.isStateChanging());
            Tree tree = buildSampleTree();
            Tree before = tree.copy();
            List<ExecutionStep> steps = op.run(tree);
            assertValidSteps(op, tree, steps);
            assertTrue(sameStructure(before.getRoot(), tree.getRoot()));
        }
    }

    @Test
    void failedValidationLeavesTreeUnchangedAndEmitsNoSteps() {
        Tree empty = TreeFactory.create(TreeType.GENERIC);
        empty.reset(null);

        Tree bal = TreeFactory.create(TreeType.BALANCED);
        bal.reset(0);
        bal.insertNode(null, 1);
        bal.insertNode(1, 2);
        bal.insertNode(1, 3);

        List<Operation> invalidOnEmpty = List.of(
                new InsertOperation(1, 10),
                new DeleteOperation(1),
                new UpdateOperation(1, 2),
                new TraverseOperation(new DFSTraversal()),
                new SearchOperation(1, new BFSTraversal())
        );
        for (Operation op : invalidOnEmpty) {
            assertThrows(OperationException.class, () -> op.run(empty));
            assertTrue(op.getSteps().isEmpty());
            assertTrue(empty.isEmpty());
        }

        Operation invalidCreate = new CreateOperation(-1);
        Tree balBefore = bal.copy();
        assertThrows(OperationException.class, () -> invalidCreate.run(bal));
        assertTrue(invalidCreate.getSteps().isEmpty());
        assertTrue(sameStructure(balBefore.getRoot(), bal.getRoot()));
        assertEquals(0, bal.getMaxDepthDiff());
    }
}
