package playback;

import constraint.TreeConstraint;
import model.Tree;
import model.TreeType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple mutable {@link Tree} implementation for playback/history unit tests.
 */
class TestTree extends Tree {
    private final List<Integer> values;

    TestTree(Integer... initialValues) {
        super(TreeType.GENERIC);
        this.values = new ArrayList<>();
        Collections.addAll(this.values, initialValues);
    }

    private TestTree(List<Integer> values) {
        super(TreeType.GENERIC);
        this.values = new ArrayList<>(values);
    }

    void addValue(int value) {
        values.add(value);
    }

    void clearValues() {
        values.clear();
    }

    List<Integer> getValues() {
        return List.copyOf(values);
    }

    @Override
    protected List<TreeConstraint> buildConstraints() {
        return List.of();
    }

    @Override
    public Tree copy() {
        return new TestTree(values);
    }

    @Override
    public boolean isEmpty() {
        return values.isEmpty();
    }
}
