package operation;

//import java.util.List; unused
import java.util.Set;
import model.Tree;

public class CreateOperation extends Operation {
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "Create Tree",
            "procedure createTree(k)",
            "  clear existing nodes",
            "  if balanced then set maxDepthDiff = k",
            "  return empty tree"
    );

    private final Integer maxDepthDiff;

    public CreateOperation(Integer maxDepthDiff) {
        this.maxDepthDiff = maxDepthDiff;
    }

    @Override
    protected void validate(Tree tree) {
        if (tree == null) {
            throw new OperationException("Tree cannot be null.");
        }
        if (tree.getType().isBalanced() && (maxDepthDiff == null || maxDepthDiff < 0)) {
            throw new OperationException(
                    "A balanced tree needs a non-negative leaf depth difference.");
        }
    }

    @Override
    protected void generateSteps(Tree tree) {
        addStep(tree, 1, Set.of(), HighlightType.NONE, "Clearing existing tree...");
        tree.reset(maxDepthDiff);
        if (tree.getType().isBalanced()) {
            addStep(tree, 2, Set.of(), HighlightType.NONE,
                    "Set max leaf depth difference k = " + maxDepthDiff + ".");
        }
        addStep(tree, 3, Set.of(), HighlightType.NONE,
                "Created empty " + tree.getType() + " tree.");
    }

    @Override
    public String getName() {
        return "Create";
    }

    @Override
    public PseudoCode getPseudoCode() {
        return PSEUDO_CODE;
    }

    @Override
    public boolean isStateChanging() {
        return true;
    }
}
