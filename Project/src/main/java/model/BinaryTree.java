package model;

import constraint.MaxChildrenConstraint;
import constraint.TreeConstraint;
import java.util.List;

public class BinaryTree extends Tree {
    public BinaryTree() {
        super(TreeType.BINARY);
    }

    @Override
    protected List<TreeConstraint> buildConstraints() {
        return List.of(new MaxChildrenConstraint(2));
    }
}
