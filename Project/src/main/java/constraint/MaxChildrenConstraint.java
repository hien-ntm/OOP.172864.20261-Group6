package constraint;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import model.TreeNode;

public class MaxChildrenConstraint implements TreeConstraint {
    private final int maxChildren;

    public MaxChildrenConstraint(int maxChildren) {
        if (maxChildren < 0) {
            throw new IllegalArgumentException("The child limit must be non-negative.");
        }
        this.maxChildren = maxChildren;
    }

    @Override
    public Optional<String> validate(TreeNode root) {
        if (root != null && exceedsLimit(root)) {
            return Optional.of("Each node may have at most " + maxChildren + " children.");
        }
        return Optional.empty();
    }

    private boolean exceedsLimit(TreeNode node) {
        Deque<TreeNode> pending = new ArrayDeque<>();
        pending.add(node);
        while (!pending.isEmpty()) {
            List<TreeNode> children = pending.remove().getChildren();
            if (children.size() > maxChildren) {
                return true;
            }
            pending.addAll(children);
        }
        return false;
    }
}
