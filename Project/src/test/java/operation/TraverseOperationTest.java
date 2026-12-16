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
import traversal.BFSTraversal;
import traversal.DFSTraversal;

class TraverseOperationTest {

    private static Tree wideTree() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);
        tree.insertNode(1, 4);
        tree.insertNode(2, 5);
        tree.insertNode(4, 6);
        return tree;
    }

    @Test
    void dfsProducesGrowingVisitedOrderAndCompleteStep() {
        Tree tree = wideTree();
        TraverseOperation op = new TraverseOperation(new DFSTraversal());
        List<ExecutionStep> steps = op.run(tree);

        assertFalse(op.isStateChanging());
        assertEquals(7, steps.size());

        List<Integer> expected = List.of(1, 2, 5, 3, 4, 6);
        for (int i = 0; i < expected.size(); i++) {
            ExecutionStep step = steps.get(i);
            assertEquals(HighlightType.CURRENT, step.getHighlightType());
            assertEquals(Set.of(expected.get(i)), step.getHighlightedValues());
            assertEquals(expected.subList(0, i + 1), step.getVisitedOrder());
            assertEquals(2, step.getLineNumber());
        }

        ExecutionStep finalStep = steps.get(6);
        assertEquals(HighlightType.NONE, finalStep.getHighlightType());
        assertTrue(finalStep.getHighlightedValues().isEmpty());
        assertEquals(expected, finalStep.getVisitedOrder());
        assertEquals(op.getPseudoCode().size() - 1, finalStep.getLineNumber());
    }

    @Test
    void bfsProducesLevelOrderOnSingleAndWideTrees() {
        Tree single = TreeFactory.create(TreeType.GENERIC);
        single.reset(null);
        single.insertNode(null, 42);

        List<ExecutionStep> singleSteps = new TraverseOperation(new BFSTraversal()).run(single);
        assertEquals(2, singleSteps.size());
        assertEquals(List.of(42), singleSteps.get(1).getVisitedOrder());

        Tree wide = wideTree();
        List<ExecutionStep> wideSteps = new TraverseOperation(new BFSTraversal()).run(wide);
        assertEquals(7, wideSteps.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6), wideSteps.get(6).getVisitedOrder());
        assertTrue(wide.contains(1) && wide.contains(6));
    }

    @Test
    void rejectsEmptyTreeAndNullStrategy() {
        Tree empty = TreeFactory.create(TreeType.GENERIC);
        empty.reset(null);

        assertThrows(OperationException.class,
                () -> new TraverseOperation(new DFSTraversal()).run(empty));
        assertThrows(OperationException.class,
                () -> new TraverseOperation(null).run(wideTree()));
    }
}
