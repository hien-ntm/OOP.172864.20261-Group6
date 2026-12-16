package controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.application.Platform;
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
import model.Tree;
import model.TreeFactory;
import model.TreeType;
import operation.CreateOperation;
import operation.DeleteOperation;
import operation.ExecutionStep;
import operation.HighlightType;
import operation.InsertOperation;
import operation.Operation;
import operation.OperationException;
import operation.SearchOperation;
import operation.TraverseOperation;
import operation.UpdateOperation;
import playback.ExecutionPlayer;
import playback.HistoryManager;
import playback.PlaybackState;
import traversal.BFSTraversal;
import traversal.DFSTraversal;
import traversal.TraversalStrategy;
import view.TreeRenderer;

public class VisualizationController {
    @FXML private Button createButton;
    @FXML private Button insertButton;
    @FXML private Button deleteButton;
    @FXML private Button updateButton;
    @FXML private Button traverseButton;
    @FXML private Button searchButton;
    @FXML private Button backButton;
    @FXML private Label currentTreeTypeLabel;

    @FXML private Pane treeDisplayPane;
    @FXML private TextArea pseudoCodeArea;

    @FXML private Button undoButton;
    @FXML private Button redoButton;
    @FXML private Button stepBackwardButton;
    @FXML private Button pauseButton;
    @FXML private Button continueButton;
    @FXML private Button stepForwardButton;
    @FXML private ProgressBar executionProgressBar;

    @FXML private Label executionResultLabel;
    @FXML private Label statusLabel;
    @FXML private Label traversalOrderLabel;

    private String currentTreeTypeName = "";
    private TreeType currentTreeType = TreeType.GENERIC;
    private Tree currentTree;
    private TreeRenderer treeRenderer;
    private final ExecutionPlayer executionPlayer = new ExecutionPlayer();
    private final HistoryManager historyManager = new HistoryManager();
    private List<String> currentCodeLines = List.of();

    public void initialize() {
        treeRenderer = new TreeRenderer(treeDisplayPane);
        executionPlayer.setOnStepChanged(this::refreshPlaybackView);
        executionPlayer.setStepDelayMs(1200); // 1.2 giây mỗi bước (hoặc 1000 cho 1 giây)
        treeDisplayPane.widthProperty().addListener((obs, oldVal, newVal) -> redrawCurrentTree());
        updatePlaybackControls(false, false, false, false, false, false);
    }

    public void setTreeType(String treeTypeName) {
        this.currentTreeTypeName = treeTypeName;
        this.currentTreeType = parseTreeType(treeTypeName);
        this.currentTree = TreeFactory.create(currentTreeType);
        historyManager.clear();
        executionPlayer.loadSteps(List.of());
        currentTreeTypeLabel.setText("Current Tree Type: " + treeTypeName);

        if (isBalancedTreeType()) {
            statusLabel.setText("Status: Select k to initialize " + treeTypeName);
            Platform.runLater(() -> promptAndRunCreate(false));
        } else {
            runCreateInternal(null, false);
        }
    }

    private TreeType parseTreeType(String treeTypeName) {
        return switch (treeTypeName) {
            case "Binary Tree" -> TreeType.BINARY;
            case "Balanced Tree" -> TreeType.BALANCED;
            case "Balanced Binary Tree" -> TreeType.BALANCED_BINARY;
            default -> TreeType.GENERIC;
        };
    }

    private boolean isBalancedTreeType() {
        return currentTreeType == TreeType.BALANCED || currentTreeType == TreeType.BALANCED_BINARY;
    }

    // ==================== 6 OPERATIONS ====================

    @FXML
    private void onCreate(ActionEvent event) {
        if (isBalancedTreeType()) {
            promptAndRunCreate(true);
        } else {
            Alert confirm = new Alert(AlertType.CONFIRMATION);
            confirm.setTitle("Create " + currentTreeTypeName);
            confirm.setHeaderText("Initialize a new empty " + currentTreeTypeName + "?");
            confirm.setContentText("Current tree data on screen will be cleared.");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    runCreateInternal(null, true);
                }
            });
        }
    }

    private void promptAndRunCreate(boolean recordHistory) {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Create " + currentTreeTypeName);
        dialog.setHeaderText("Configure Balance Constraint (k)");
        dialog.setContentText("Enter max leaf depth difference k (integer >= 0):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int k = Integer.parseInt(input.trim());
                if (k < 0) {
                    showError("Invalid Input", "Parameter k must be >= 0.");
                    return;
                }
                if (k <= 1) {
                    showInfo("Balance Constraint Notice",
                        "With k = " + k + ", insertions/deletions causing leaf depth difference > " + k + " will be rejected.");
                }
                runCreateInternal(k, recordHistory);
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid integer for k.");
            }
        });
    }

    private void runCreateInternal(Integer k, boolean recordHistory) {
        if (currentTree == null) {
            currentTree = TreeFactory.create(currentTreeType);
        }
        executeOperation(new CreateOperation(k), recordHistory);
    }

    @FXML
    private void onInsert(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Insert Node");
        dialog.setHeaderText("Insert a new integer node into " + currentTreeTypeName);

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

        grid.add(new Label("Node Value (int):"), 0, 0);
        grid.add(valueField, 1, 0);
        grid.add(new Label("Parent Value (int):"), 0, 1);
        grid.add(parentField, 1, 1);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == okButtonType) {
            try {
                int value = Integer.parseInt(valueField.getText().trim());
                String parentText = parentField.getText().trim();
                Integer parentValue = parentText.isEmpty() ? null : Integer.parseInt(parentText);
                executeOperation(new InsertOperation(parentValue, value), true);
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
                executeOperation(new DeleteOperation(value), true);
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
        newField.setPromptText("New value");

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
                executeOperation(new UpdateOperation(oldVal, newVal), true);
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

        dialog.showAndWait().ifPresent(choice -> {
            TraversalStrategy strategy = "BFS".equals(choice) ? new BFSTraversal() : new DFSTraversal();
            executeOperation(new TraverseOperation(strategy), true);
        });
    }

    @FXML
    private void onSearch(ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Search Node");
        dialog.setHeaderText("Search for a node value in " + currentTreeTypeName);

        ButtonType okButtonType = new ButtonType("Search", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField targetField = new TextField();
        targetField.setPromptText("e.g. 20");
        ComboBox<String> strategyBox = new ComboBox<>();
        strategyBox.getItems().addAll("DFS", "BFS");
        strategyBox.setValue("DFS");

        grid.add(new Label("Target Value (int):"), 0, 0);
        grid.add(targetField, 1, 0);
        grid.add(new Label("Strategy:"), 0, 1);
        grid.add(strategyBox, 1, 1);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == okButtonType) {
            try {
                int target = Integer.parseInt(targetField.getText().trim());
                TraversalStrategy strategy = "BFS".equals(strategyBox.getValue())
                        ? new BFSTraversal() : new DFSTraversal();
                executeOperation(new SearchOperation(target, strategy), true);
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid integer value.");
            }
        }
    }

    private void executeOperation(Operation operation, boolean allowHistory) {
        try {
            Tree previousSnapshot = currentTree.copy();
            List<ExecutionStep> steps = operation.run(currentTree);

            if (allowHistory && operation.isStateChanging()) {
                historyManager.recordBeforeChange(previousSnapshot, operation.getName());
            }

            currentCodeLines = operation.getPseudoCode().getLines();
            executionPlayer.loadSteps(steps);
            executionPlayer.play();
        } catch (OperationException ex) {
            showError(operation.getName() + " Failed", ex.getMessage());
            statusLabel.setText("Status: " + ex.getMessage());
        }
    }

    // ==================== 6 PLAYBACK & HISTORY CONTROLS ====================

    @FXML
    private void onUndo(ActionEvent event) {
        if (!historyManager.canUndo()) {
            return;
        }
        executionPlayer.stop();
        currentTree = historyManager.undo(currentTree);
        executionPlayer.loadSteps(List.of());
        currentCodeLines = List.of();
        renderPseudoCode(currentCodeLines, -1);
        executionResultLabel.setText("Execution Result: Undo applied");
        statusLabel.setText("Status: Restored previous tree state");
        traversalOrderLabel.setText("Traversal Order: -");
        redrawCurrentTree();
    }

    @FXML
    private void onRedo(ActionEvent event) {
        if (!historyManager.canRedo()) {
            return;
        }
        executionPlayer.stop();
        currentTree = historyManager.redo(currentTree);
        executionPlayer.loadSteps(List.of());
        currentCodeLines = List.of();
        renderPseudoCode(currentCodeLines, -1);
        executionResultLabel.setText("Execution Result: Redo applied");
        statusLabel.setText("Status: Reapplied tree state");
        traversalOrderLabel.setText("Traversal Order: -");
        redrawCurrentTree();
    }

    @FXML
    private void onStepBackward(ActionEvent event) {
        executionPlayer.stepBackward();
    }

    @FXML
    private void onPause(ActionEvent event) {
        executionPlayer.pause();
        refreshPlaybackView();
    }

    @FXML
    private void onContinue(ActionEvent event) {
        if (executionPlayer.getState() == PlaybackState.IDLE
                || executionPlayer.getState() == PlaybackState.COMPLETED) {
            executionPlayer.play();
        } else {
            executionPlayer.continuePlayback();
        }
        refreshPlaybackView();
    }

    @FXML
    private void onStepForward(ActionEvent event) {
        executionPlayer.stepForward();
    }

    // ==================== UI SYNC HELPERS ====================

    private void refreshPlaybackView() {
        ExecutionStep step = executionPlayer.getCurrentStep();
        if (step == null) {
            executionProgressBar.setProgress(0.0);
            redrawCurrentTree();
            syncControlButtons();
            return;
        }

        renderPseudoCode(currentCodeLines, step.getLineNumber());
        executionProgressBar.setProgress(executionPlayer.getProgress());
        executionResultLabel.setText("Execution Result: " + step.getMessage());
        statusLabel.setText(String.format(
                "Status: Step %d/%d (%s)",
                executionPlayer.getCurrentIndex() + 1,
                executionPlayer.getTotalSteps(),
                executionPlayer.getState()));

        List<Integer> visited = step.getVisitedOrder();
        if (visited == null || visited.isEmpty()) {
            traversalOrderLabel.setText("Traversal Order: -");
        } else {
            String orderText = visited.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(" -> "));
            traversalOrderLabel.setText("Traversal Order: " + orderText);
        }

        Tree stepTree = (step.getTreeState() != null) ? step.getTreeState() : currentTree;
        treeRenderer.renderTree(stepTree, step.getHighlightedValues(), step.getHighlightType());
        syncControlButtons();
    }

    private void redrawCurrentTree() {
        ExecutionStep step = executionPlayer.getCurrentStep();
        if (step != null && step.getTreeState() != null) {
            treeRenderer.renderTree(step.getTreeState(), step.getHighlightedValues(), step.getHighlightType());
        } else {
            treeRenderer.renderTree(currentTree, Set.of(), HighlightType.NONE);
        }
    }

    private void syncControlButtons() {
        PlaybackState state = executionPlayer.getState();
        boolean isPlaying = (state == PlaybackState.PLAYING);
        boolean canBack = executionPlayer.canStepBackward();
        boolean canForward = executionPlayer.canStepForward();
        boolean canContinue = !isPlaying && executionPlayer.getTotalSteps() > 0 && canForward;

        updatePlaybackControls(
                historyManager.canUndo(),
                historyManager.canRedo(),
                canBack,
                canForward,
                isPlaying,
                canContinue);
    }

    public void renderPseudoCode(List<String> lines, int activeLineIndex) {
        if (lines == null || lines.isEmpty()) {
            pseudoCodeArea.clear();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            String prefix = (i == activeLineIndex) ? "▶ " : "  ";
            sb.append(prefix).append(lines.get(i)).append("\n");
        }
        pseudoCodeArea.setText(sb.toString());
    }

    public void updatePlaybackControls(boolean canUndo, boolean canRedo,
                                       boolean canStepBack, boolean canStepForward,
                                       boolean canPause, boolean canContinue) {
        undoButton.setDisable(!canUndo);
        redoButton.setDisable(!canRedo);
        stepBackwardButton.setDisable(!canStepBack);
        stepForwardButton.setDisable(!canStepForward);
        pauseButton.setDisable(!canPause);
        continueButton.setDisable(!canContinue);
    }

    @FXML
    private void onBackToMenu(ActionEvent event) {
        executionPlayer.stop();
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
