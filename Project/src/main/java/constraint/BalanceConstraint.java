package constraint;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import model.TreeNode;

public class BalanceConstraint implements TreeConstraint {
    private final int maxDepthDiff;

    public BalanceConstraint(int maxDepthDiff) {
        if (maxDepthDiff < 0) {
            throw new IllegalArgumentException("The leaf depth difference must be non-negative.");
        }
        this.maxDepthDiff = maxDepthDiff;
    }

    @Override
    public Optional<String> validate(TreeNode root) {
        if (root != null && maxLeafDepth(root) - minLeafDepth(root) > maxDepthDiff) {
            return Optional.of("Leaf depths may differ by at most " + maxDepthDiff + ".");
        }
        return Optional.empty();
    }

    private int minLeafDepth(TreeNode node) {
        return leafDepth(node, true);
    }

    private int maxLeafDepth(TreeNode node) {
        return leafDepth(node, false);
    }

    // In level order the first leaf is shallowest and the final level contains only leaves.
    private int leafDepth(TreeNode root, boolean stopAtFirstLeaf) {
        Deque<TreeNode> level = new ArrayDeque<>();
        level.add(root);
        int depth = 0;
        while (true) {
            for (int remaining = level.size(); remaining > 0; remaining--) {
                TreeNode node = level.remove();
                if (stopAtFirstLeaf && node.isLeaf()) {
                    return depth;
                }
                level.addAll(node.getChildren());
            }
            if (level.isEmpty()) {
                return depth;
            }
            depth++;
        }
    }
}
