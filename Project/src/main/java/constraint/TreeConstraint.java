package constraint;

import java.util.Optional;
import model.TreeNode;

public interface TreeConstraint {
    /** Checks the proposed root (null for an empty tree) without changing it. */
    Optional<String> validate(TreeNode root);
}
