package model;

import java.util.Collections;
import java.util.List;

/**
 * TEMPORARY STUB for TV4 independent compilation.
 * Replace with TV2's actual TreeNode implementation during integration.
 */
public class TreeNode {
    private final int value;

    public TreeNode(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public List<TreeNode> getChildren() {
        return Collections.emptyList();
    }
}
