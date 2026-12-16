package model;

import constraint.BalanceConstraint;
import constraint.TreeConstraint;
import java.util.List;

public class BalancedTree extends Tree {
    public BalancedTree() {
        super(TreeType.BALANCED);
    }

    @Override
    protected List<TreeConstraint> buildConstraints() {
        return List.of(new BalanceConstraint(getMaxDepthDiff()));
    }
}
