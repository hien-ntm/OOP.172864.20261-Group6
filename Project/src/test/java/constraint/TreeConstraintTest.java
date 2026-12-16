package constraint;

import java.util.List;
import model.GenericTree;
import model.Tree;
import model.TreeNode;

public class TreeConstraintTest {
    public static void main(String[] args) {
        TreeConstraintTest suite = new TreeConstraintTest();
        List<Runnable> tests = List.of(
                suite::testLimitsMustBeNonNegative,
                suite::testMaxChildrenChecksInternalNodes,
                suite::testEmptyTreesAndSingleLeavesPass,
                suite::testBalanceUsesTheShallowestAndDeepestLeaves);
        tests.forEach(Runnable::run);
        System.out.println("PASS: All " + tests.size() + " constraint tests passed.");
    }

    public void testLimitsMustBeNonNegative() {
        expectInvalid(() -> new BalanceConstraint(-1));
        expectInvalid(() -> new MaxChildrenConstraint(-1));
    }

    public void testMaxChildrenChecksInternalNodes() {
        Tree tree = new GenericTree();
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(2, 3);
        tree.insertNode(2, 4);
        TreeConstraint two = new MaxChildrenConstraint(2);
        check(two.validate(tree.getRoot()).isEmpty(), "Exactly two children pass");
        tree.insertNode(2, 5);
        TreeNode parent = tree.findNode(2);
        List<TreeNode> children = parent.getChildren();
        check(two.validate(tree.getRoot()).isPresent(), "A third child below the root fails");
        check(parent.getChildren().equals(children), "Validation preserves the children");
        check(new MaxChildrenConstraint(0).validate(tree.findNode(5)).isEmpty(), "A leaf has zero children");
    }

    public void testEmptyTreesAndSingleLeavesPass() {
        Tree tree = new GenericTree();
        tree.reset(null);
        TreeConstraint balance = new BalanceConstraint(0);
        check(balance.validate(null).isEmpty() && new MaxChildrenConstraint(0).validate(null).isEmpty(),
                "Both constraints accept an empty tree");
        tree.insertNode(null, 1);
        check(balance.validate(tree.getRoot()).isEmpty(), "Root is the only leaf");
        tree.insertNode(1, 2);
        tree.insertNode(2, 3);
        tree.insertNode(3, 4);
        check(balance.validate(tree.getRoot()).isEmpty(), "A single leaf at depth three also passes");
    }

    public void testBalanceUsesTheShallowestAndDeepestLeaves() {
        Tree tree = new GenericTree();
        tree.reset(null);
        tree.insertNode(null, 1);
        tree.insertNode(1, 2);
        tree.insertNode(1, 3);
        tree.insertNode(2, 4);
        tree.insertNode(4, 5);
        TreeNode root = tree.getRoot();
        check(new BalanceConstraint(2).validate(root).isEmpty(), "Leaf depths 1 and 3 meet k = 2");
        check(new BalanceConstraint(1).validate(root).isPresent(), "Leaf depths 1 and 3 exceed k = 1");
        check(tree.findNode(3).isLeaf() && tree.findNode(5).isLeaf(), "Both original leaves still exist");
    }

    private static void expectInvalid(Runnable constructor) {
        try {
            constructor.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Negative limit accepted");
    }

    private static void check(boolean passed, String message) {
        if (!passed) {
            throw new AssertionError(message);
        }
    }
}
