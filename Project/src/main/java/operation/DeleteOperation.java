package operation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import model.Tree;
import model.TreeNode;

public class DeleteOperation extends Operation {
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "Delete Node",
            "procedure delete(targetVal)",
            "  node = locate(targetVal)",
            "  collect node and its subtree",
            "  check balance constraint after removal",
            "  remove node and subtree"
    );

    private final int targetValue;

    public DeleteOperation(int targetValue) {
        this.targetValue = targetValue;
    }

    @Override
    protected void validate(Tree tree) {
        if (tree == null) {
            throw new OperationException("Tree cannot be null.");
        }
        if (tree.isEmpty()) {
            throw new OperationException("Cannot delete from an empty tree.");
        }
        Optional<String> error = tree.checkDelete(targetValue);
        if (error.isPresent()) {
            throw new OperationException(error.get());
        }
    }

    @Override
    protected void generateSteps(Tree tree) {
        TreeNode target = locate(tree, targetValue, 1, 1);
        Set<Integer> subtreeValues = collectSubtreeValues(target);

        addStep(tree, 2, subtreeValues, HighlightType.REMOVED,
                "Marked node " + targetValue + " and its subtree ("
                        + subtreeValues.size() + " node(s)) for removal.");
        addStep(tree, 3, subtreeValues, HighlightType.REMOVED,
                "Balance constraint satisfied.");

        tree.removeNode(targetValue);
        String doneMsg = tree.isEmpty()
                ? "Removed root; tree is now empty."
                : "Removed node " + targetValue + " and its subtree.";
        addStep(tree, 4, Set.of(), HighlightType.NONE, doneMsg);
    }

    private static Set<Integer> collectSubtreeValues(TreeNode root) {
        Set<Integer> values = new LinkedHashSet<>();
        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            TreeNode current = queue.remove();
            values.add(current.getValue());
            queue.addAll(current.getChildren());
        }
        return values;
    }

    @Override
    public String getName() {
        return "Delete";
    }

    @Override
    public PseudoCode getPseudoCode() {
        return PSEUDO_CODE;
    }

    @Override
    public boolean isStateChanging() {
        return true;
    }
}
