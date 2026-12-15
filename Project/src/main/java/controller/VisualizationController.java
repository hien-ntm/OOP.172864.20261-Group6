package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;

public class VisualizationController {
    // Operation Toolbar
    @FXML
    private Button insertButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button traverseButton;
    @FXML
    private Button searchButton;
    @FXML
    private Label currentTreeTypeLabel;
    
    // Tree Visualization
    @FXML
    private Pane treeDisplayPane;
    
    // Pseudocode
    @FXML
    private TextArea pseudoCodeArea;

    // Playback Controls
    @FXML
    private Button undoButton;
    @FXML
    private Button redoButton;
    @FXML
    private Button stepBackwardButton;
    @FXML
    private Button pauseButton;
    @FXML
    private Button continueButton;
    @FXML
    private Button stepForwardButton;

    // Execution Information
    @FXML
    private Label executionResultLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label traversalOrderLabel;
    
    public void setTreeType(String treeType) {
        currentTreeTypeLabel.setText(treeType);
    }
}