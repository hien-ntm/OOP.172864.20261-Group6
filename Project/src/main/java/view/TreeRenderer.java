package view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import model.Tree;
import model.TreeNode;
import model.TreeType;
import operation.HighlightType;

public class TreeRenderer {

    private static final double NODE_RADIUS = 20.0;
    private static final double VERTICAL_GAP = 70.0;
    private static final double HORIZONTAL_GAP = 55.0;
    private static final double TOP_PADDING = 45.0;

    private final Pane canvas;

    public static class RenderNode {
        public final int value;
        public final boolean isBinary;
        public RenderNode left;
        public RenderNode right;
        public final List<RenderNode> children = new ArrayList<>();

        double x;
        double y;
        double subtreeWidth;

        public RenderNode(int value, boolean isBinary) {
            this.value = value;
            this.isBinary = isBinary;
        }
    }

    public TreeRenderer(Pane canvas) {
        this.canvas = canvas;
    }

    public void clearTree() {
        canvas.getChildren().clear();
    }

    public void renderTree(Tree tree, Set<Integer> highlightedValues, HighlightType highlightType) {
        if (tree == null || tree.getRoot() == null) {
            clearTree();
            return;
        }
        boolean isBinary = tree.getType() == TreeType.BINARY
                || tree.getType() == TreeType.BALANCED_BINARY;
        RenderNode root = toRenderNode(tree.getRoot(), isBinary);
        renderTree(root, highlightedValues, highlightType);
    }

    public void renderTree(RenderNode root, Set<Integer> highlightedValues) {
        renderTree(root, highlightedValues, HighlightType.CURRENT);
    }

    public void renderTree(RenderNode root, Set<Integer> highlightedValues, HighlightType highlightType) {
        clearTree();
        if (root == null) {
            return;
        }

        Set<Integer> highlights = (highlightedValues != null) ? highlightedValues : Collections.emptySet();
        HighlightType effectiveType = (highlightType != null) ? highlightType : HighlightType.NONE;

        computeSubtreeWidth(root);
        int levels = computeTreeHeight(root);
        double treeHeight = (levels - 1) * VERTICAL_GAP + TOP_PADDING * 2;

        // Lấy kích thước khung nhìn thực tế của ScrollPane viewport
        double viewportWidth = 560.0;
        double viewportHeight = 400.0;
        if (canvas.getParent() != null && canvas.getParent().getLayoutBounds().getWidth() > 0) {
            viewportWidth = canvas.getParent().getLayoutBounds().getWidth();
            viewportHeight = canvas.getParent().getLayoutBounds().getHeight();
        }

        double requiredWidth = Math.max(viewportWidth, root.subtreeWidth + 80.0);
        double requiredHeight = Math.max(viewportHeight, treeHeight + 40.0);

        // Cập nhật kích thước thật của Pane để ScrollPane tự bật thanh cuộn ngang/dọc
        canvas.setMinSize(requiredWidth, requiredHeight);
        canvas.setPrefSize(requiredWidth, requiredHeight);

        double startX = requiredWidth / 2.0;
        assignPositions(root, startX, TOP_PADDING);

        drawEdges(root);
        drawNodes(root, highlights, effectiveType);
    }

    private RenderNode toRenderNode(TreeNode node, boolean isBinary) {
        if (node == null) {
            return null;
        }
        RenderNode renderNode = new RenderNode(node.getValue(), isBinary);
        if (isBinary) {
            renderNode.left = toRenderNode(node.getLeft(), true);
            renderNode.right = toRenderNode(node.getRight(), true);
        } else {
            for (TreeNode child : node.getChildren()) {
                renderNode.children.add(toRenderNode(child, false));
            }
        }
        return renderNode;
    }

    private double computeSubtreeWidth(RenderNode node) {
        if (node == null) {
            return 0;
        }
        if (node.isBinary) {
            if (node.left == null && node.right == null) {
                node.subtreeWidth = HORIZONTAL_GAP;
            } else {
                double leftW = (node.left != null) ? computeSubtreeWidth(node.left) : HORIZONTAL_GAP * 0.75;
                double rightW = (node.right != null) ? computeSubtreeWidth(node.right) : HORIZONTAL_GAP * 0.75;
                node.subtreeWidth = leftW + rightW;
            }
        } else {
            if (node.children.isEmpty()) {
                node.subtreeWidth = HORIZONTAL_GAP;
            } else {
                double totalWidth = 0;
                for (RenderNode child : node.children) {
                    totalWidth += computeSubtreeWidth(child);
                }
                node.subtreeWidth = totalWidth;
            }
        }
        return node.subtreeWidth;
    }
    
    private int computeTreeHeight(RenderNode node) {
        if (node == null) {
            return 0;
        }
        if (node.isBinary) {
            return 1 + Math.max(computeTreeHeight(node.left), computeTreeHeight(node.right));
        }
        int maxChildHeight = 0;
        for (RenderNode child : node.children) {
            maxChildHeight = Math.max(maxChildHeight, computeTreeHeight(child));
        }
        return 1 + maxChildHeight;
    }

    private void assignPositions(RenderNode node, double x, double y) {
        if (node == null) {
            return;
        }
        node.x = x;
        node.y = y;

        double nextY = y + VERTICAL_GAP;
        if (node.isBinary) {
            double leftW = (node.left != null) ? node.left.subtreeWidth : HORIZONTAL_GAP * 0.75;
            double rightW = (node.right != null) ? node.right.subtreeWidth : HORIZONTAL_GAP * 0.75;

            if (node.left != null) {
                assignPositions(node.left, x - rightW / 2.0, nextY);
            }
            if (node.right != null) {
                assignPositions(node.right, x + leftW / 2.0, nextY);
            }
        } else {
            double currentX = x - node.subtreeWidth / 2.0;
            for (RenderNode child : node.children) {
                double childCenterX = currentX + child.subtreeWidth / 2.0;
                assignPositions(child, childCenterX, nextY);
                currentX += child.subtreeWidth;
            }
        }
    }

    private void drawEdges(RenderNode node) {
        if (node == null) {
            return;
        }
        if (node.isBinary) {
            if (node.left != null) {
                drawLine(node, node.left);
                drawEdges(node.left);
            }
            if (node.right != null) {
                drawLine(node, node.right);
                drawEdges(node.right);
            }
        } else {
            for (RenderNode child : node.children) {
                drawLine(node, child);
                drawEdges(child);
            }
        }
    }

    private void drawLine(RenderNode parent, RenderNode child) {
        Line line = new Line(parent.x, parent.y, child.x, child.y);
        line.setStroke(Color.web("#555555"));
        line.setStrokeWidth(2.0);
        canvas.getChildren().add(line);
    }

    private void drawNodes(RenderNode node, Set<Integer> highlightedValues, HighlightType highlightType) {
        if (node == null) {
            return;
        }

        boolean isHighlighted = highlightedValues.contains(node.value) && highlightType != HighlightType.NONE;

        Circle circle = new Circle(node.x, node.y, NODE_RADIUS);
        circle.setFill(isHighlighted ? fillColorFor(highlightType) : Color.web("#E3F2FD"));
        circle.setStroke(isHighlighted ? strokeColorFor(highlightType) : Color.web("#1565C0"));
        circle.setStrokeWidth(isHighlighted ? 3.0 : 2.0);

        Text text = new Text(String.valueOf(node.value));
        text.setFont(Font.font("System", FontWeight.BOLD, 14));
        text.setFill(Color.web("#1A237E"));

        double textWidth = text.getLayoutBounds().getWidth();
        double textHeight = text.getLayoutBounds().getHeight();
        text.setX(node.x - textWidth / 2.0);
        text.setY(node.y + textHeight / 4.0);

        canvas.getChildren().addAll(circle, text);

        if (node.isBinary) {
            drawNodes(node.left, highlightedValues, highlightType);
            drawNodes(node.right, highlightedValues, highlightType);
        } else {
            for (RenderNode child : node.children) {
                drawNodes(child, highlightedValues, highlightType);
            }
        }
    }

    private Color fillColorFor(HighlightType type) {
        return switch (type) {
            case CURRENT -> Color.web("#FFD54F");
            case FOUND -> Color.web("#81C784");
            case NEW_NODE -> Color.web("#4FC3F7");
            case REMOVED, ERROR -> Color.web("#E57373");
            case NONE -> Color.web("#E3F2FD");
        };
    }

    private Color strokeColorFor(HighlightType type) {
        return switch (type) {
            case CURRENT -> Color.web("#E65100");
            case FOUND -> Color.web("#2E7D32");
            case NEW_NODE -> Color.web("#0277BD");
            case REMOVED, ERROR -> Color.web("#C62828");
            case NONE -> Color.web("#1565C0");
        };
    }
}
