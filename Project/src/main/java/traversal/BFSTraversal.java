package traversal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import model.Tree;
import model.TreeNode;
import operation.PseudoCode;

public class BFSTraversal implements TraversalStrategy {
    private static final int VISIT_LINE = 3;
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "BFS Traversal (Level-Order)",
            "procedure bfs(root)",
            "  enqueue(root)",
            "  while queue is not empty:",
            "    node = dequeue(); visit(node)",
            "    enqueue(node.children)",
            "  traversal complete"
    );

    @Override
    public List<TreeNode> traverse(Tree tree) {
        if (tree == null || tree.isEmpty()) {
            return List.of();
        }
        List<TreeNode> result = new ArrayList<>();
        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.add(tree.getRoot());
        while (!queue.isEmpty()) {
            TreeNode current = queue.remove();
            result.add(current);
            queue.addAll(current.getChildren());
        }
        return List.copyOf(result);
    }

    @Override
    public String getName() {
        return "BFS";
    }

    @Override
    public PseudoCode getPseudoCode() {
        return PSEUDO_CODE;
    }

    @Override
    public int getVisitLine() {
        return VISIT_LINE;
    }
}
