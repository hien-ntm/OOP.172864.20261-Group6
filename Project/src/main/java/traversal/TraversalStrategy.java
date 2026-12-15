package traversal;

import java.util.List;
import model.Tree;
import model.TreeNode;
import operation.PseudoCode;

public interface TraversalStrategy {
    List<TreeNode> traverse(Tree tree);

    String getName();

    PseudoCode getPseudoCode();

    int getVisitLine();
}