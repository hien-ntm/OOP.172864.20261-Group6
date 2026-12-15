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

class UpdateOperationTest {

    private static Tree sampleTree() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 10);
        tree.insertNode(10, 20);
        tree.insertNode(10, 30);
        tree.insertNode(20, 40);
        return tree;
    }

    @Test
    void updatesLeafAndRootWhilePreservingStructure() {
        Tree tree = sampleTree();

        List<ExecutionStep> leafSteps = new UpdateOperation(40, 45).run(tree);
        assertFalse(tree.contains(40));
        assertTrue(tree.contains(45));
        assertEquals(20, tree.findNode(45).getParent().getValue());
        assertEquals(Set.of(45), leafSteps.get(leafSteps.size() - 1).getHighlightedValues());

        new UpdateOperation(10, 15).run(tree);
        assertEquals(15, tree.getRoot().getValue());
        assertEquals(2, tree.getRoot().getChildren().size());
    }

    @Test
    void allowsSameValueUpdatePerTv2() {
        Tree tree = sampleTree();
        UpdateOperation op = new UpdateOperation(20, 20);

        List<ExecutionStep> steps = op.run(tree);
        assertTrue(op.isStateChanging());
        assertTrue(tree.contains(20));
        assertFalse(steps.isEmpty());
    }

    @Test
    void rejectsEmptyTreeMissingCurrentAndDuplicateNewValue() {
        Tree empty = TreeFactory.create(TreeType.GENERIC);
        empty.reset(null);
        assertThrows(OperationException.class, () -> new UpdateOperation(10, 20).run(empty));

        Tree tree = sampleTree();
        assertThrows(OperationException.class, () -> new UpdateOperation(99, 50).run(tree));
        assertThrows(OperationException.class, () -> new UpdateOperation(20, 30).run(tree));
        assertTrue(tree.contains(20));
        assertTrue(tree.contains(30));
    }
}
