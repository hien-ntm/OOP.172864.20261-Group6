package view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class TreeRenderer {

    private static final double NODE_RADIUS = 20.0;
    private static final double VERTICAL_GAP = 70.0;
    private static final double HORIZONTAL_GAP = 55.0;
    private static final double TOP_PADDING = 45.0;

    private final Pane canvas;

    /**
     * Cấu trúc dữ liệu trung gian phục vụ vẽ cây.
     * Giúp tách biệt logic vẽ khỏi cấu trúc nội tại của package model,
     */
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

    // Xóa toàn bộ hình vẽ hiện tại trên vùng hiển thị cây.
    public void clearTree() {
        canvas.getChildren().clear();
    }

    //Vẽ cây từ cấu trúc RenderNode và tô sáng các giá trị node nằm trong highlightedValues.
    public void renderTree(RenderNode root, Set<Integer> highlightedValues) {
        clearTree();
        if (root == null) {
            return;
        }

        Set<Integer> highlights = (highlightedValues != null) ? highlightedValues : Collections.emptySet();

        // B1: Tính chiều rộng từng cây con và gán tọa độ (x, y)
        computeSubtreeWidth(root);
        double paneWidth = canvas.getWidth() > 0 ? canvas.getWidth() : 560.0;
        double startX = Math.max(paneWidth / 2.0, root.subtreeWidth / 2.0 + 30.0);
        assignPositions(root, startX, TOP_PADDING);

        // B2: Vẽ cạnh (Edges) trước để đường nối nằm dưới hình tròn node
        drawEdges(root);

        // B3: Vẽ các node và giá trị bên trong
        drawNodes(root, highlights);
    }

    // ==================== THUẬT TOÁN TÍNH TỌA ĐỘ ====================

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

    // ==================== VẼ HÌNH HỌC JAVAFX ====================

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

    private void drawNodes(RenderNode node, Set<Integer> highlightedValues) {
        if (node == null) {
            return;
        }

        boolean isHighlighted = highlightedValues.contains(node.value);

        Circle circle = new Circle(node.x, node.y, NODE_RADIUS);
        circle.setFill(isHighlighted ? Color.web("#FFD54F") : Color.web("#E3F2FD"));
        circle.setStroke(isHighlighted ? Color.web("#E65100") : Color.web("#1565C0"));
        circle.setStrokeWidth(isHighlighted ? 3.0 : 2.0);

        Text text = new Text(String.valueOf(node.value));
        text.setFont(Font.font("System", FontWeight.BOLD, 14));
        text.setFill(Color.web("#1A237E"));

        // Căn chữ nằm chính giữa tâm hình tròn
        double textWidth = text.getLayoutBounds().getWidth();
        double textHeight = text.getLayoutBounds().getHeight();
        text.setX(node.x - textWidth / 2.0);
        text.setY(node.y + textHeight / 4.0);

        canvas.getChildren().addAll(circle, text);

        if (node.isBinary) {
            drawNodes(node.left, highlightedValues);
            drawNodes(node.right, highlightedValues);
        } else {
            for (RenderNode child : node.children) {
                drawNodes(child, highlightedValues);
            }
        }
    }

}