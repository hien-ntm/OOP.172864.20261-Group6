package operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeNode;
import traversal.TraversalStrategy;

public class TraverseOperation extends Operation {
    private final TraversalStrategy strategy;

    public TraverseOperation(TraversalStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    protected void validate(Tree tree) {
        if (tree == null) {
            throw new OperationException("Tree cannot be null.");
        }
        if (strategy == null) {
            throw new OperationException("Traversal strategy cannot be null.");
        }
        if (tree.isEmpty()) {
            throw new OperationException("Tree is empty; no nodes to traverse.");
        }
    }

    @Override
    protected void generateSteps(Tree tree) {
        List<TreeNode> order = strategy.traverse(tree);
        List<Integer> visited = new ArrayList<>();
        int visitLine = strategy.getVisitLine();

        for (TreeNode node : order) {
            int val = node.getValue();
            visited.add(val);
            addStep(tree, visitLine, Set.of(val), HighlightType.CURRENT, visited,
                    "Visited node " + val + ".");
        }

        int completeLine = getPseudoCode().size() - 1;
        addStep(tree, completeLine, Set.of(), HighlightType.NONE, visited,
                "Traversal complete: " + visited);
    }

    @Override
    public String getName() {
        return strategy == null ? "Traverse" : "Traverse (" + strategy.getName() + ")";
    }

    @Override
    public PseudoCode getPseudoCode() {
        return strategy == null ? PseudoCode.of("Traverse") : strategy.getPseudoCode();
    }

    @Override
    public boolean isStateChanging() {
        return false;
    }
}
