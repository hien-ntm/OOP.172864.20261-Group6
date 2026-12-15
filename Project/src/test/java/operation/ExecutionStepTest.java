package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeFactory;
import model.TreeType;
import org.junit.jupiter.api.Test;

class ExecutionStepTest {

    @Test
    void sixArgConstructorStoresAllFieldsImmutably() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 10);

        Set<Integer> highlighted = new HashSet<>(Set.of(10));
        List<Integer> visited = new ArrayList<>(List.of(10));

        ExecutionStep step = new ExecutionStep(
                2, "Found 10", highlighted, HighlightType.FOUND, visited, tree);

        highlighted.add(99);
        visited.add(99);

        assertEquals(2, step.getLineNumber());
        assertEquals("Found 10", step.getMessage());
        assertEquals(Set.of(10), step.getHighlightedValues());
        assertEquals(HighlightType.FOUND, step.getHighlightType());
        assertEquals(List.of(10), step.getVisitedOrder());
        assertThrows(UnsupportedOperationException.class, () -> step.getHighlightedValues().add(5));
        assertThrows(UnsupportedOperationException.class, () -> step.getVisitedOrder().add(5));
    }

    @Test
    void fiveArgOverloadDefaultsToHighlightTypeNone() {
        ExecutionStep step = new ExecutionStep(0, "Init", null, null, null);
        assertEquals(HighlightType.NONE, step.getHighlightType());
        assertTrue(step.getHighlightedValues().isEmpty());
        assertTrue(step.getVisitedOrder().isEmpty());
    }

    @Test
    void mutatingLiveTreeDoesNotAlterStoredSnapshot() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);

        ExecutionStep step = new ExecutionStep(
                1, "Root only", Set.of(1), HighlightType.NEW_NODE, List.of(), tree);

        tree.insertNode(1, 2);
        tree.updateValue(1, 99);

        assertTrue(step.getTreeState().contains(1));
        assertFalse(step.getTreeState().contains(2));
        assertFalse(step.getTreeState().contains(99));
    }
}
