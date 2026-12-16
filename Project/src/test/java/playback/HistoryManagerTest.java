package playback;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HistoryManagerTest {

    @Test
    void initialStacksAreEmpty() {
        HistoryManager history = new HistoryManager();

        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
        assertEquals(0, history.getUndoCount());
        assertEquals(0, history.getRedoCount());
        assertThrows(IllegalStateException.class, () -> history.undo(new TestTree()));
        assertThrows(IllegalStateException.class, () -> history.redo(new TestTree()));
    }

    @Test
    void undoAndRedoSequenceRestoresStatesCorrectly() {
        HistoryManager history = new HistoryManager();

        TestTree state0 = new TestTree();
        history.recordBeforeChange(state0, "Insert 10");
        TestTree state1 = new TestTree(10);

        history.recordBeforeChange(state1, "Insert 20");
        TestTree state2 = new TestTree(10, 20);

        assertEquals(2, history.getUndoCount());
        assertEquals(0, history.getRedoCount());

        TestTree afterUndo1 = (TestTree) history.undo(state2);
        assertEquals(List.of(10), afterUndo1.getValues());
        assertEquals(1, history.getUndoCount());
        assertEquals(1, history.getRedoCount());

        TestTree afterUndo2 = (TestTree) history.undo(afterUndo1);
        assertTrue(afterUndo2.isEmpty());
        assertFalse(history.canUndo());
        assertEquals(2, history.getRedoCount());

        TestTree afterRedo1 = (TestTree) history.redo(afterUndo2);
        assertEquals(List.of(10), afterRedo1.getValues());

        TestTree afterRedo2 = (TestTree) history.redo(afterRedo1);
        assertEquals(List.of(10, 20), afterRedo2.getValues());
        assertFalse(history.canRedo());
    }

    @Test
    void newChangeAfterUndoClearsRedoBranch() {
        HistoryManager history = new HistoryManager();

        history.recordBeforeChange(new TestTree(), "Insert 10");
        TestTree afterInsert10 = new TestTree(10);

        TestTree undone = (TestTree) history.undo(afterInsert10);
        assertTrue(history.canRedo());

        history.recordBeforeChange(undone, "Insert 99");
        assertFalse(history.canRedo());
        assertEquals(0, history.getRedoCount());
        assertEquals(1, history.getUndoCount());
    }

    @Test
    void clearAndMaxHistorySizeAreEnforced() {
        HistoryManager history = new HistoryManager(2);

        history.recordBeforeChange(new TestTree(1), "Op 1");
        history.recordBeforeChange(new TestTree(1, 2), "Op 2");
        history.recordBeforeChange(new TestTree(1, 2, 3), "Op 3");

        assertEquals(2, history.getUndoCount());

        TestTree current = new TestTree(1, 2, 3, 4);
        TestTree prev1 = (TestTree) history.undo(current);
        assertEquals(List.of(1, 2, 3), prev1.getValues());

        TestTree prev2 = (TestTree) history.undo(prev1);
        assertEquals(List.of(1, 2), prev2.getValues());
        assertFalse(history.canUndo());

        history.clearRedo();
        assertFalse(history.canRedo());

        history.recordBeforeChange(prev2, "Op 4");
        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    void rejectsNonPositiveMaxHistorySize() {
        assertThrows(IllegalArgumentException.class, () -> new HistoryManager(0));
        assertThrows(IllegalArgumentException.class, () -> new HistoryManager(-5));
    }
}
