package traversal;

import java.util.ArrayList;
import java.util.List;
import model.Tree;
import model.TreeNode;
import operation.PseudoCode;

public class DFSTraversal implements TraversalStrategy {
    private static final int VISIT_LINE = 2;
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "DFS Traversal (Pre-Order)",
            "procedure dfs(node)",
            "  if node == null then return",
            "  visit(node)",
            "  for each child in node.children: dfs(child)",
            "  traversal complete"
    );

    @Override
    public List<TreeNode> traverse(Tree tree) {
        if (tree == null || tree.isEmpty()) {
            return List.of();
        }
        List<TreeNode> result = new ArrayList<>();
        dfs(tree.getRoot(), result);
        return List.copyOf(result);
    }

    private void dfs(TreeNode node, List<TreeNode> result) {
        if (node == null) {
            return;
        }
        result.add(node);
        for (TreeNode child : node.getChildren()) {
            dfs(child, result);
        }
    }

    @Override
    public String getName() {
        return "DFS";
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
