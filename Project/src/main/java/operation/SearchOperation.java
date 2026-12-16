package operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.Tree;
import model.TreeNode;
import traversal.TraversalStrategy;

public class SearchOperation extends Operation {
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "Search Node",
            "procedure search(targetVal)",
            "  for each node in traversal order:",
            "    if node.value == targetVal:",
            "      return FOUND",
            "  return NOT_FOUND"
    );

    private final int searchValue;
    private final TraversalStrategy strategy;

    public SearchOperation(int searchValue, TraversalStrategy strategy) {
        this.searchValue = searchValue;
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
            throw new OperationException("Tree is empty; cannot search.");
        }
    }

    @Override
    protected void generateSteps(Tree tree) {
        List<TreeNode> order = strategy.traverse(tree);
        List<Integer> visited = new ArrayList<>();
        for (TreeNode node : order) {
            int val = node.getValue();
            visited.add(val);
            addStep(tree, 1, Set.of(val), HighlightType.CURRENT, visited,
                    "Inspecting node " + val + ".");
            if (val == searchValue) {
                addStep(tree, 3, Set.of(searchValue), HighlightType.FOUND, visited,
                        "Found value " + searchValue + "!");
                return;
            }
        }
        addStep(tree, 4, Set.of(), HighlightType.NONE, visited,
                "Value " + searchValue + " not found.");
    }

    @Override
    public String getName() {
        return strategy == null ? "Search" : "Search (" + strategy.getName() + ")";
    }

    @Override
    public PseudoCode getPseudoCode() {
        return PSEUDO_CODE;
    }

    @Override
    public boolean isStateChanging() {
        return false;
    }
}
