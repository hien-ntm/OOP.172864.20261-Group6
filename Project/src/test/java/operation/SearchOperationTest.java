package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
//import java.util.Set; unsued
import model.Tree;
import model.TreeFactory;
import model.TreeType;
import org.junit.jupiter.api.Test;
import traversal.BFSTraversal;
import traversal.DFSTraversal;

class SearchOperationTest {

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
    void findsFirstMiddleAndLastWithExpectedInspectedPrefixes() {
        Tree tree = sampleTree();

        // First (root) with DFS
        SearchOperation firstOp = new SearchOperation(1, new DFSTraversal());
        List<ExecutionStep> firstSteps = firstOp.run(tree);
        assertFalse(firstOp.isStateChanging());
        assertEquals(2, firstSteps.size());
        assertEquals(HighlightType.FOUND, firstSteps.get(1).getHighlightType());
        assertEquals(List.of(1), firstSteps.get(1).getVisitedOrder());

        // Middle with DFS: 1, 2, 4 -> found 4
        List<ExecutionStep> midDfs = new SearchOperation(4, new DFSTraversal()).run(tree);
        ExecutionStep lastMidDfs = midDfs.get(midDfs.size() - 1);
        assertEquals(HighlightType.FOUND, lastMidDfs.getHighlightType());
        assertEquals(List.of(1, 2, 4), lastMidDfs.getVisitedOrder());

        // Last with BFS: 1, 2, 3, 4, 5 -> found 5
        List<ExecutionStep> lastBfs = new SearchOperation(5, new BFSTraversal()).run(tree);
        ExecutionStep lastStepBfs = lastBfs.get(lastBfs.size() - 1);
        assertEquals(HighlightType.FOUND, lastStepBfs.getHighlightType());
        assertEquals(List.of(1, 2, 3, 4, 5), lastStepBfs.getVisitedOrder());
    }

    @Test
    void notFoundProducesValidFinalStepAndLeavesTreeUnchanged() {
        Tree tree = sampleTree();
        List<ExecutionStep> steps = new SearchOperation(99, new BFSTraversal()).run(tree);

        ExecutionStep finalStep = steps.get(steps.size() - 1);
        assertEquals(HighlightType.NONE, finalStep.getHighlightType());
        assertTrue(finalStep.getHighlightedValues().isEmpty());
        assertEquals(List.of(1, 2, 3, 4, 5), finalStep.getVisitedOrder());
        assertTrue(tree.contains(1) && tree.contains(5));
        assertFalse(tree.contains(99));
    }

    @Test
    void rejectsEmptyTreeAndNullStrategy() {
        Tree empty = TreeFactory.create(TreeType.GENERIC);
        empty.reset(null);

        assertThrows(OperationException.class,
                () -> new SearchOperation(1, new DFSTraversal()).run(empty));
        assertThrows(OperationException.class,
                () -> new SearchOperation(1, null).run(sampleTree()));
    }
}
