package operation;

import model.Tree;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * TEMPORARY STUB for TV4 independent compilation.
 * Replace with TV3's actual ExecutionStep implementation during integration.
 */
public class ExecutionStep {
    private final int lineNumber;
    private final String message;
    private final Set<Integer> highlightedValues;
    private final List<Integer> visitedOrder;
    private final Tree treeState;

    public ExecutionStep(int lineNumber,
                         String message,
                         Set<Integer> highlightedValues,
                         List<Integer> visitedOrder,
                         Tree treeState) {
        this.lineNumber = lineNumber;
        this.message = message;
        this.highlightedValues = highlightedValues == null
                ? Collections.emptySet()
                : Set.copyOf(highlightedValues);
        this.visitedOrder = visitedOrder == null
                ? Collections.emptyList()
                : List.copyOf(visitedOrder);
        this.treeState = treeState;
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

    public List<Integer> getVisitedOrder() {
        return visitedOrder;
    }

    public Tree getTreeState() {
        return treeState;
    }
}
