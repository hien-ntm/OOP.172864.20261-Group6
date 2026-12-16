package operation;

import java.util.Optional;
import java.util.Set;
import model.Tree;

public class UpdateOperation extends Operation {
    private static final PseudoCode PSEUDO_CODE = PseudoCode.of(
            "Update Node",
            "procedure update(currentVal, newVal)",
            "  node = locate(currentVal)",
            "  check newVal uniqueness",
            "  node.value = newVal"
    );

    private final int currentValue;
    private final int newValue;

    public UpdateOperation(int currentValue, int newValue) {
        this.currentValue = currentValue;
        this.newValue = newValue;
    }

    @Override
    protected void validate(Tree tree) {
        if (tree == null) {
            throw new OperationException("Tree cannot be null.");
        }
        if (tree.isEmpty()) {
            throw new OperationException("Cannot update an empty tree.");
        }
        Optional<String> error = tree.checkUpdate(currentValue, newValue);
        if (error.isPresent()) {
            throw new OperationException(error.get());
        }
    }

    @Override
    protected void generateSteps(Tree tree) {
        locate(tree, currentValue, 1, 1);
        addStep(tree, 2, Set.of(currentValue), HighlightType.FOUND,
                "Value " + newValue + " is valid.");
        tree.updateValue(currentValue, newValue);
        addStep(tree, 3, Set.of(newValue), HighlightType.FOUND,
                "Updated node " + currentValue + " to " + newValue + ".");
    }

    @Override
    public String getName() {
        return "Update";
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
