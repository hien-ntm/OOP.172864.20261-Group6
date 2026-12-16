package controller;

import java.io.IOException;
import java.util.Optional;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class MainMenuController {

    @FXML
    private Button genericTreeButton;
    @FXML
    private Button binaryTreeButton;
    @FXML
    private Button balancedTreeButton;
    @FXML
    private Button balancedBinaryTreeButton;
    @FXML
    private Button helpButton;
    @FXML
    private Button quitButton;

    @FXML
    private void onSelectTree(ActionEvent event) {
        try {
            Button selectedButton = (Button) event.getSource();
            String treeType = selectedButton.getText();

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/visualization.fxml")
            );
            Parent root = loader.load();

            VisualizationController controller = loader.getController();
            controller.setTreeType(treeType);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Tree Visualization System - " + treeType);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onHelp(ActionEvent event) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Help - Tree Visualization System");
        alert.setHeaderText("User Guide & Rules");
        alert.setContentText(
            "1. Select a Tree Type:\n"
            + "   - Generic Tree: Unlimited children per node.\n"
            + "   - Binary Tree: At most 2 children (Left/Right).\n"
            + "   - Balanced Tree: Leaf depth difference <= k.\n"
            + "   - Balanced Binary Tree: Binary Tree + leaf depth difference <= k.\n\n"
            + "2. Operations:\n"
            + "   - Create, Insert, Delete (removes subtree), Update, Traverse (DFS/BFS), Search.\n"
            + "   - Node values must be unique integers.\n\n"
            + "3. Playback & History:\n"
            + "   - Use Step Forward / Backward, Pause / Continue to inspect algorithm steps.\n"
            + "   - Use Undo / Redo to revert or reapply tree modifications."
        );
        alert.showAndWait();
    }

    @FXML
    private void onQuit(ActionEvent event) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirm Exit");
        alert.setHeaderText("Exit Tree Visualization System?");
        alert.setContentText("Are you sure you want to quit the application?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
        }
    }
}