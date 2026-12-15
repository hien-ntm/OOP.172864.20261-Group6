package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeFactory;
import model.TreeNode;
import model.TreeType;
import org.junit.jupiter.api.Test;

class OperationTest {

    private static final PseudoCode DUMMY_CODE = PseudoCode.of(
            "Dummy", "step 0", "step 1", "step 2");

    @Test
    void runExecutesValidateBeforeGenerateStepsAndClearsPreviousSteps() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        List<String> callOrder = new ArrayList<>();

        Operation op = new Operation() {
            @Override
            protected void validate(Tree t) {
                callOrder.add("validate");
            }

            @Override
            protected void generateSteps(Tree t) {
                callOrder.add("generate");
                addStep(t, 0, Set.of(), HighlightType.NONE, "done");
            }

            @Override
            public String getName() {
                return "Dummy";
            }

            @Override
            public PseudoCode getPseudoCode() {
                return DUMMY_CODE;
            }

            @Override
            public boolean isStateChanging() {
                return false;
            }
        };

        List<ExecutionStep> firstRun = op.run(tree);
        List<ExecutionStep> secondRun = op.run(tree);

        assertEquals(List.of("validate", "generate", "validate", "generate"), callOrder);
        assertEquals(1, firstRun.size());
        assertEquals(1, secondRun.size());
        assertEquals(secondRun, op.getSteps());
    }

    @Test
    void validationFailureStopsExecutionLeavesNoStepsAndDoesNotMutateTree() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 10);

        Operation failing = new Operation() {
            @Override
            protected void validate(Tree t) {
                throw new OperationException("Invalid operation");
            }

            @Override
            protected void generateSteps(Tree t) {
                t.insertNode(10, 20);
                addStep(t, 0, Set.of(20), HighlightType.NEW_NODE, "should not run");
            }

            @Override
            public String getName() {
                return "Failing";
            }

            @Override
            public PseudoCode getPseudoCode() {
                return DUMMY_CODE;
            }

            @Override
            public boolean isStateChanging() {
                return true;
            }
        };

        OperationException ex = assertThrows(OperationException.class, () -> failing.run(tree));
        assertEquals("Invalid operation", ex.getMessage());
        assertTrue(failing.getSteps().isEmpty());
        assertFalse(tree.contains(20));
    }

    @Test
    void locateEmitsCurrentStepsUntilTargetFound() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);

        Operation locating = new Operation() {
            @Override
            protected void validate(Tree t) {}

            @Override
            protected void generateSteps(Tree t) {
                TreeNode found = locate(t, 3, 1, 2);
                assertEquals(3, found.getValue());
            }

            @Override
            public String getName() {
                return "Locate";
            }

            @Override
            public PseudoCode getPseudoCode() {
                return DUMMY_CODE;
            }

            @Override
            public boolean isStateChanging() {
                return false;
            }
        };

        List<ExecutionStep> steps = locating.run(tree);
        assertEquals(3, steps.size());
        assertEquals(HighlightType.CURRENT, steps.get(0).getHighlightType());
        assertEquals(Set.of(1), steps.get(0).getHighlightedValues());
        assertEquals(1, steps.get(0).getLineNumber());

        assertEquals(HighlightType.CURRENT, steps.get(1).getHighlightType());
        assertEquals(Set.of(2), steps.get(1).getHighlightedValues());

        assertEquals(HighlightType.FOUND, steps.get(2).getHighlightType());
        assertEquals(Set.of(3), steps.get(2).getHighlightedValues());
        assertEquals(2, steps.get(2).getLineNumber());
    }
}
