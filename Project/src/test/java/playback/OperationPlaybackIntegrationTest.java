package playback;

import model.Tree;
import model.TreeFactory;
import model.TreeType;
import operation.CreateOperation;
import operation.DeleteOperation;
import operation.ExecutionStep;
import operation.HighlightType;
import operation.InsertOperation;
import operation.Operation;
import operation.OperationException;
import operation.SearchOperation;
import operation.TraverseOperation;
import operation.UpdateOperation;
import org.junit.jupiter.api.Test;
import traversal.BFSTraversal;
import traversal.DFSTraversal;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end integration tests across TV2 (model), TV3 (operation/traversal),
 * and TV4 (playback/history).
 */
class OperationPlaybackIntegrationTest {

    private static List<ExecutionStep> executeWithHistory(
            Tree tree, Operation operation, HistoryManager history) {
        if (operation.isStateChanging()) {
            history.recordBeforeChange(tree, operation.getName());
        }
        return operation.run(tree);
    }

    @Test
    void createInsertSearchPlaybackAndUndoRedoFlow() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        HistoryManager history = new HistoryManager();
        ExecutionPlayer player = new ExecutionPlayer(100, false);

        AtomicInteger callbackCount = new AtomicInteger(0);
        player.setOnStepChanged(callbackCount::incrementAndGet);

        executeWithHistory(tree, new CreateOperation(null), history);
        executeWithHistory(tree, new InsertOperation(null, 10), history);
        executeWithHistory(tree, new InsertOperation(10, 20), history);
        List<ExecutionStep> insertSteps =
                executeWithHistory(tree, new InsertOperation(10, 30), history);

        assertEquals(4, history.getUndoCount());
        assertFalse(insertSteps.isEmpty());

        // Replay Insert(10, 30) steps forward and backward
        player.loadSteps(insertSteps);
        assertEquals(0, player.getCurrentIndex());
        assertEquals(PlaybackState.IDLE, player.getState());

        while (player.canStepForward()) {
            assertTrue(player.stepForward());
        }
        assertEquals(PlaybackState.COMPLETED, player.getState());
        assertEquals(1.0, player.getProgress());

        ExecutionStep finalInsertStep = player.getCurrentStep();
        assertNotNull(finalInsertStep);
        assertTrue(finalInsertStep.getTreeState().contains(30));

        assertTrue(player.stepBackward());
        assertEquals(PlaybackState.PAUSED, player.getState());
        assertTrue(callbackCount.get() >= insertSteps.size());

        // Search is non-state-changing: history count must not change
        Operation searchOp = new SearchOperation(20, new BFSTraversal());
        assertFalse(searchOp.isStateChanging());
        List<ExecutionStep> searchSteps = executeWithHistory(tree, searchOp, history);
        assertEquals(4, history.getUndoCount());

        player.loadSteps(searchSteps);
        player.goToStep(searchSteps.size() - 1);
        ExecutionStep foundStep = player.getCurrentStep();
        assertEquals(HighlightType.FOUND, foundStep.getHighlightType());
        assertTrue(foundStep.getHighlightedValues().contains(20));

        // Undo Insert(10, 30) and verify tree state + redo
        tree = history.undo(tree);
        assertFalse(tree.contains(30));
        assertTrue(tree.contains(20));
        assertTrue(history.canRedo());

        tree = history.redo(tree);
        assertTrue(tree.contains(30));
    }

    @Test
    void failedValidationLeavesTreeAndHistoryUnchanged() {
        Tree tree = TreeFactory.create(TreeType.BALANCED_BINARY);
        HistoryManager history = new HistoryManager();

        executeWithHistory(tree, new CreateOperation(1), history);
        executeWithHistory(tree, new InsertOperation(null, 10), history);
        executeWithHistory(tree, new InsertOperation(10, 20), history);
        executeWithHistory(tree, new InsertOperation(10, 30), history);

        int undoCountBefore = history.getUndoCount();
        Operation invalidThirdChild = new InsertOperation(10, 40);

        // Validate before recording history, matching controller contract
        assertThrows(OperationException.class, () -> invalidThirdChild.run(tree));
        assertEquals(undoCountBefore, history.getUndoCount());
        assertFalse(tree.contains(40));
    }

    @Test
    void updateTraverseAndDeleteWorkWithPlaybackAndHistory() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        HistoryManager history = new HistoryManager();
        ExecutionPlayer player = new ExecutionPlayer(100, false);

        executeWithHistory(tree, new CreateOperation(null), history);
        executeWithHistory(tree, new InsertOperation(null, 10), history);
        executeWithHistory(tree, new InsertOperation(10, 20), history);
        executeWithHistory(tree, new InsertOperation(10, 30), history);

        executeWithHistory(tree, new UpdateOperation(20, 25), history);
        assertTrue(tree.contains(25));
        assertFalse(tree.contains(20));

        Operation traverseOp = new TraverseOperation(new DFSTraversal());
        assertFalse(traverseOp.isStateChanging());
        List<ExecutionStep> traverseSteps = executeWithHistory(tree, traverseOp, history);
        player.loadSteps(traverseSteps);
        player.goToStep(traverseSteps.size() - 1);
        assertEquals(List.of(10, 25, 30), player.getCurrentStep().getVisitedOrder());

        List<ExecutionStep> deleteSteps =
                executeWithHistory(tree, new DeleteOperation(30), history);
        player.loadSteps(deleteSteps);
        assertFalse(tree.contains(30));

        // Undo Delete(30) restores 30; redo removes it again
        tree = history.undo(tree);
        assertTrue(tree.contains(30));
        tree = history.redo(tree);
        assertFalse(tree.contains(30));
    }
}
