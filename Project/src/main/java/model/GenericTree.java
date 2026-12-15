package model;

import constraint.TreeConstraint;
import java.util.List;

public class GenericTree extends Tree {
    public GenericTree() {
        super(TreeType.GENERIC);
    }

    @Override
    protected List<TreeConstraint> buildConstraints() {
        return List.of();
    }
}
