package traversal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import model.Tree;
import model.TreeFactory;
import model.TreeNode;
import model.TreeType;
import org.junit.jupiter.api.Test;

class TraversalStrategyTest {
    private final TraversalStrategy dfs = new DFSTraversal();
    private final TraversalStrategy bfs = new BFSTraversal();

    private static List<Integer> valuesOf(List<TreeNode> nodes) {
        return nodes.stream().map(TreeNode::getValue).toList();
    }

    @Test
    void emptyTreeReturnsEmptyList() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);

        assertTrue(dfs.traverse(tree).isEmpty());
        assertTrue(bfs.traverse(tree).isEmpty());
    }

    @Test
    void singleNodeTreeReturnsRootOnly() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 10);

        assertEquals(List.of(10), valuesOf(dfs.traverse(tree)));
        assertEquals(List.of(10), valuesOf(bfs.traverse(tree)));
    }

    @Test
    void deepChainPreservesTopDownOrder() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(2, 3);
        tree.insertNode(3, 4);

        assertEquals(List.of(1, 2, 3, 4), valuesOf(dfs.traverse(tree)));
        assertEquals(List.of(1, 2, 3, 4), valuesOf(bfs.traverse(tree)));
    }

    @Test
    void wideGenericTreeDiffersBetweenDfsAndBfs() {
        Tree tree = TreeFactory.create(TreeType.GENERIC);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);
        tree.insertNode(1, 4);
        tree.insertNode(2, 5);
        tree.insertNode(2, 6);
        tree.insertNode(4, 7);

        assertEquals(List.of(1, 2, 5, 6, 3, 4, 7), valuesOf(dfs.traverse(tree)));
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), valuesOf(bfs.traverse(tree)));
    }

    @Test
    void binaryTreeVisitsLeftBeforeRight() {
        Tree tree = TreeFactory.create(TreeType.BINARY);
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);
        tree.insertNode(2, 4);
        tree.insertNode(2, 5);

        assertEquals(List.of(1, 2, 4, 5, 3), valuesOf(dfs.traverse(tree)));
        assertEquals(List.of(1, 2, 3, 4, 5), valuesOf(bfs.traverse(tree)));
    }

    @Test
    void metadataAndVisitLineAreValid() {
        assertEquals("DFS", dfs.getName());
        assertEquals("BFS", bfs.getName());
        assertTrue(dfs.getVisitLine() >= 0 && dfs.getVisitLine() < dfs.getPseudoCode().size());
        assertTrue(bfs.getVisitLine() >= 0 && bfs.getVisitLine() < bfs.getPseudoCode().size());
    }
}
