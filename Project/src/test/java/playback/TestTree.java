package playback;

import model.Tree;
import model.TreeNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple mutable {@link Tree} implementation for playback/history unit tests.
 */
class TestTree extends Tree {
    private final List<Integer> values;

    TestTree(Integer... initialValues) {
        this.values = new ArrayList<>();
        Collections.addAll(this.values, initialValues);
    }

    private TestTree(List<Integer> values) {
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
    public Tree copy() {
        return new TestTree(values);
    }

    @Override
    public boolean isEmpty() {
        return values.isEmpty();
    }

    @Override
    public TreeNode getRoot() {
        return values.isEmpty() ? null : new TreeNode(values.get(0));
    }
}
