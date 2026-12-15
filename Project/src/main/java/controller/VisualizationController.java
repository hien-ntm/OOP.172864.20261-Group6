package controller;

import java.io.IOException;
import java.util.Optional;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class VisualizationController {
    // Operation Toolbar
    @FXML private Button createButton;
    @FXML private Button insertButton;
    @FXML private Button deleteButton;
    @FXML private Button updateButton;
    @FXML private Button traverseButton;
    @FXML private Button searchButton;
    @FXML private Button backButton;
    @FXML private Label currentTreeTypeLabel;

    // Tree Visualization
    @FXML private Pane treeDisplayPane;

    // Pseudocode
    @FXML private TextArea pseudoCodeArea;

    // Playback Controls
    @FXML private Button undoButton;
    @FXML private Button redoButton;
    @FXML private Button stepBackwardButton;
    @FXML private Button pauseButton;
    @FXML private Button continueButton;
    @FXML private Button stepForwardButton;
    @FXML private ProgressBar executionProgressBar;

    // Execution Information
    @FXML private Label executionResultLabel;
    @FXML private Label statusLabel;
    @FXML private Label traversalOrderLabel;

    private String currentTreeType = "";

    public void setTreeType(String treeType) {
        this.currentTreeType = treeType;
        currentTreeTypeLabel.setText("Current Tree Type: " + treeType);
    }

    private boolean isBinaryTreeType() {
        return currentTreeType.equals("Binary Tree") || currentTreeType.equals("Balanced Binary Tree");
    }

    private boolean isBalancedTreeType() {
        return currentTreeType.equals("Balanced Tree") || currentTreeType.equals("Balanced Binary Tree");
    }

    // ==================== 6 OPERATIONS ====================

    @FXML
    private void onCreate(ActionEvent event) {
        if (isBalancedTreeType()) {
            TextInputDialog dialog = new TextInputDialog("1");
            dialog.setTitle("Create " + currentTreeType);
            dialog.setHeaderText("Configure Balance Constraint (k)");
            dialog.setContentText("Enter max leaf depth difference k (integer >= 0):");

            dialog.showAndWait().ifPresent(input -> {
                try {
                    int k = Integer.parseInt(input.trim());
                    if (k < 0) {
                        showError("Invalid Input", "Parameter k must be >= 0.");
                        return;
                    }
                    // Hướng dẫn người dùng khi k nhỏ
                    if (k <= 1) {
                        showInfo("Balance Constraint Notice",
                            "With k = " + k + ", insertions/deletions causing leaf depth difference > " + k + " will be rejected.");
                    }
                    statusLabel.setText("Status: Created " + currentTreeType + " (k = " + k + ")");
                    executionResultLabel.setText("Execution Result: New tree initialized");
                    // TODO: Gọi TreeFactory.createTree(currentTreeType, k)
                } catch (NumberFormatException e) {
                    showError("Invalid Input", "Please enter a valid integer for k.");
                }
            });
        } else {
            Alert confirm = new Alert(AlertType.CONFIRMATION);
            confirm.setTitle("Create " + currentTreeType);
            confirm.setHeaderText("Initialize a new empty " + currentTreeType + "?");
            confirm.setContentText("Current tree data on screen will be cleared.");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    statusLabel.setText("Status: Created empty " + currentTreeType);
                    executionResultLabel.setText("Execution Result: New tree initialized");
                    // TODO: Gọi TreeFactory.createTree(currentTreeType)
                }
            });
        }
    }

    @FXML
    private void onInsert(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Insert Node");
        dialog.setHeaderText("Insert a new integer node into " + currentTreeType);

        ButtonType okButtonType = new ButtonType("Insert", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField valueField = new TextField();
        valueField.setPromptText("e.g. 15");

        TextField parentField = new TextField();
        parentField.setPromptText("Leave empty if tree is empty");

        ComboBox<String> positionBox = new ComboBox<>();
        positionBox.getItems().addAll("Left", "Right");
        positionBox.setValue("Left");

        grid.add(new Label("Node Value (int):"), 0, 0);
        grid.add(valueField, 1, 0);
        grid.add(new Label("Parent Value (int):"), 0, 1);
        grid.add(parentField, 1, 1);

        // Chỉ hiện chọn Left/Right với Binary / Balanced Binary Tree
        if (isBinaryTreeType()) {
            grid.add(new Label("Child Position:"), 0, 2);
            grid.add(positionBox, 1, 2);
        }

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == okButtonType) {
            try {
                int value = Integer.parseInt(valueField.getText().trim());
                String parentText = parentField.getText().trim();
                Integer parentValue = parentText.isEmpty() ? null : Integer.parseInt(parentText);
                String position = isBinaryTreeType() ? positionBox.getValue() : "N/A";

                statusLabel.setText("Status: Insert requested (val=" + value + ", parent=" + parentValue + ", pos=" + position + ")");
                // TODO: Gọi InsertOperation
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Node value and Parent value must be valid integers.");
            }
        }
    }

    @FXML
    private void onDelete(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Delete Node");
        dialog.setHeaderText("Delete node (and its entire subtree)");
        dialog.setContentText("Enter node value to delete (int):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int value = Integer.parseInt(input.trim());
                statusLabel.setText("Status: Delete requested (val=" + value + ")");
                // TODO: Gọi DeleteOperation
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid integer value.");
            }
        });
    }

    @FXML
    private void onUpdate(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Node");
        dialog.setHeaderText("Update an existing node's integer value");

        ButtonType okButtonType = new ButtonType("Update", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField oldField = new TextField();
        oldField.setPromptText("Current value");
        TextField newField = new TextField();
        newField.setPromptText("New unique value");

        grid.add(new Label("Current Value:"), 0, 0);
        grid.add(oldField, 1, 0);
        grid.add(new Label("New Value:"), 0, 1);
        grid.add(newField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == okButtonType) {
            try {
                int oldVal = Integer.parseInt(oldField.getText().trim());
                int newVal = Integer.parseInt(newField.getText().trim());
                statusLabel.setText("Status: Update requested (" + oldVal + " -> " + newVal + ")");
                // TODO: Gọi UpdateOperation
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Both old and new values must be valid integers.");
            }
        }
    }

    @FXML
    private void onTraverse(ActionEvent event) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("DFS", "DFS", "BFS");
        dialog.setTitle("Traverse Tree");
        dialog.setHeaderText("Select Traversal Strategy");
        dialog.setContentText("Algorithm:");

        dialog.showAndWait().ifPresent(strategy -> {
            statusLabel.setText("Status: Traverse requested (" + strategy + ")");
            // TODO: Gọi TraverseOperation(strategy)
        });
    }

    @FXML
    private void onSearch(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Search Node");
        dialog.setHeaderText("Search for a node value in the tree");
        dialog.setContentText("Enter target value (int):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int target = Integer.parseInt(input.trim());
                statusLabel.setText("Status: Search requested (target=" + target + ")");
                // TODO: Gọi SearchOperation(target)
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid integer value.");
            }
        });
    }

    // ==================== NAVIGATION & ALERTS ====================

    @FXML
    private void onBackToMenu(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/main-menu.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Tree Visualization System");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String header, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String header, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}