package operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeNode;
import traversal.DFSTraversal;
import traversal.TraversalStrategy;

public abstract class Operation {
    protected final List<ExecutionStep> steps = new ArrayList<>();
    protected final TraversalStrategy locator = new DFSTraversal();

    public final List<ExecutionStep> run(Tree tree) {
        steps.clear();
        validate(tree);
        generateSteps(tree);
        return List.copyOf(steps);
    }

    protected abstract void validate(Tree tree);

    protected abstract void generateSteps(Tree tree);

    public abstract String getName();

    public abstract PseudoCode getPseudoCode();

    public abstract boolean isStateChanging();

    public List<ExecutionStep> getSteps() {
        return List.copyOf(steps);
    }

    protected void addStep(
            Tree tree,
            int line,
            Set<Integer> highlighted,
            HighlightType type,
            String message) {
        addStep(tree, line, highlighted, type, List.of(), message);
    }

    protected void addStep(
            Tree tree,
            int line,
            Set<Integer> highlighted,
            HighlightType type,
            List<Integer> visitedOrder,
            String message) {
        steps.add(new ExecutionStep(
                line,
                message,
                highlighted,
                type,
                visitedOrder,
                tree == null ? null : tree.copy()));
    }

    protected TreeNode locate(Tree tree, int value, int scanLine, int foundLine) {
        for (TreeNode node : locator.traverse(tree)) {
            if (node.getValue() == value) {
                addStep(tree, foundLine, Set.of(value), HighlightType.FOUND,
                        "Found node " + value + ".");
                return node;
            }
            addStep(tree, scanLine, Set.of(node.getValue()), HighlightType.CURRENT,
                    "Checking node " + node.getValue() + "...");
        }
        throw new OperationException("Value " + value + " does not exist.");
    }
}
