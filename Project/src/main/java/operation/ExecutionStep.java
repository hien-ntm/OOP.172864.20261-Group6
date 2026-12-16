package operation;

import java.util.List;
import java.util.Set;
import model.Tree;

public final class ExecutionStep {
    private final int lineNumber;
    private final String message;
    private final Set<Integer> highlightedValues;
    private final HighlightType highlightType;
    private final List<Integer> visitedOrder;
    private final Tree treeState;

    public ExecutionStep(
            int lineNumber,
            String message,
            Set<Integer> highlightedValues,
            HighlightType highlightType,
            List<Integer> visitedOrder,
            Tree treeState) {
        this.lineNumber = lineNumber;
        this.message = message == null ? "" : message;
        this.highlightedValues = highlightedValues == null
                ? Set.of()
                : Set.copyOf(highlightedValues);
        this.highlightType = highlightType == null ? HighlightType.NONE : highlightType;
        this.visitedOrder = visitedOrder == null
                ? List.of()
                : List.copyOf(visitedOrder);
        this.treeState = treeState == null ? null : treeState.copy();
    }

    public ExecutionStep(
            int lineNumber,
            String message,
            Set<Integer> highlightedValues,
            List<Integer> visitedOrder,
            Tree treeState) {
        this(lineNumber, message, highlightedValues, HighlightType.NONE, visitedOrder, treeState);
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getMessage() {
        return message;
    }

    public Set<Integer> getHighlightedValues() {
        return highlightedValues;
    }

    public HighlightType getHighlightType() {
        return highlightType;
    }

    public List<Integer> getVisitedOrder() {
        return visitedOrder;
    }

    public Tree getTreeState() {
        return treeState;
    }
}
