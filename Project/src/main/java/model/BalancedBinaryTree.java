package model;

import constraint.BalanceConstraint;
import constraint.MaxChildrenConstraint;
import constraint.TreeConstraint;
import java.util.List;

public class BalancedBinaryTree extends Tree {
    public BalancedBinaryTree() {
        super(TreeType.BALANCED_BINARY);
    }

    @Override
    protected List<TreeConstraint> buildConstraints() {
        return List.of(new MaxChildrenConstraint(2), new BalanceConstraint(getMaxDepthDiff()));
    }
}
