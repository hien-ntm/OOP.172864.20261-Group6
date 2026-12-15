package operation;

import java.util.Optional;
import java.util.Set;
import model.Tree;

public class InsertOperation extends Operation {
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "Insert Node",
            "procedure insert(parentVal, newVal)",
            "  if tree is empty:",
            "    create root(newVal); return",
            "  parent = locate(parentVal)",
            "  check uniqueness, capacity, and balance",
            "  attach newVal to parent"
    );

    private final Integer parentValue;
    private final int newValue;

    public InsertOperation(Integer parentValue, int newValue) {
        this.parentValue = parentValue;
        this.newValue = newValue;
    }

    @Override
    protected void validate(Tree tree) {
        if (tree == null) {
            throw new OperationException("Tree cannot be null.");
        }
        Optional<String> error = tree.checkInsert(parentValue, newValue);
        if (error.isPresent()) {
            throw new OperationException(error.get());
        }
    }

    @Override
    protected void generateSteps(Tree tree) {
        if (tree.isEmpty()) {
            addStep(tree, 1, Set.of(), HighlightType.NONE,
                    "Tree is empty; creating root node.");
            tree.insertNode(null, newValue);
            addStep(tree, 2, Set.of(newValue), HighlightType.NEW_NODE,
                    "Inserted root node " + newValue + ".");
            return;
        }

        locate(tree, parentValue, 3, 3);
        addStep(tree, 4, Set.of(parentValue), HighlightType.FOUND,
                "Constraints satisfied for parent " + parentValue + ".");
        tree.insertNode(parentValue, newValue);
        addStep(tree, 5, Set.of(newValue), HighlightType.NEW_NODE,
                "Inserted node " + newValue + " under parent " + parentValue + ".");
    }

    @Override
    public String getName() {
        return "Insert";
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
