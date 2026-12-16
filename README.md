# Tree Visualization System (OOP.172864.20261 — Group 6)

A Java 21 + JavaFX 21 desktop application for visualizing and explaining core operations on tree data structures step by step, featuring synchronized pseudo-code highlighting, interactive playback controls, and Undo/Redo history.

---

## Demo Video

* **Application Demo:** [Watch Demo Video](https://www.google.com/search?q=https%3A%2F%2Fdrive.google.com%2Ffile%2Fd%2F1OlSMGoLXJ5cJsSImfop6tZMpie-77O3N%2Fview)

---

## Team Members & Assignment

| Role | Name | Student ID | Primary Packages & Deliverables |
| :--- | :--- | :--- | :--- |
| **TV1** (Leader) | Lê Mạnh Trường | `202416375` | `app`, `controller`, `view`, `resources/view/*.fxml`, General Class Diagram, integration coordination |
| **TV2** | Đặng Đình Khánh | `202400052` | `model`, `constraint`, model & constraint unit tests, Model/Constraint Class Diagram |
| **TV3** | Nguyễn Trần Minh Hiến | `202416198` | `operation`, `traversal`, operation/traversal/integration tests, Operation/Traversal Class Diagram, full-app wiring & report |
| **TV4** | Ngô Minh Hiến | `202416486` | `playback`, playback & history unit tests, Playback/History Class Diagram, presentation & demo video |

---

## Key Features

* **Four Tree Variants:**
  * **Generic Tree** (`GenericTree`): Unlimited children per node.
  * **Binary Tree** (`BinaryTree`): At most 2 children per node (auto-assigned left first, then right).
  * **Balanced Tree** (`BalancedTree`): Generic tree enforcing a user-chosen maximum leaf-depth difference `k >= 0`.
  * **Balanced Binary Tree** (`BalancedBinaryTree`): Combines both binary and balanced (`k >= 0`) constraints.
* **Six Operations:** `Create`, `Insert`, `Delete` (removes node and its subtree), `Update`, `Traverse` (`DFS` / `BFS`), and `Search` (`DFS` / `BFS`).
* **Step-by-Step Visualization & Controls:**
  * Color-coded node highlighting (`CURRENT`, `FOUND`, `NEW_NODE`, `REMOVED`, `ERROR`).
  * Synchronized pseudo-code panel with active-line indicator (`▶`) and execution progress bar.
  * Playback controls (`Step Backward`, `Pause`, `Continue`, `Step Forward`) and `Undo` / `Redo` for state-changing operations (`Create`, `Insert`, `Delete`, `Update`).

---

## Repository Structure

```text
OOP.172864.20261-Group6/
├── README.md
└── Project/
    ├── pom.xml                                 # Maven configuration (Java 21, JavaFX 21.0.13, JUnit 5.11.4)
    ├── design/                                 # Astah (.asta) files and exported (.png) UML diagrams
    ├── presentation/
    │   └── Group6_OOP_Presentation.pptx        # Final presentation slides
    ├── report/
    │   └── Report.docx                         # Capstone project report
    └── src/
        ├── main/
        │   ├── java/
        │   │   ├── app/                        # Main, Launcher
        │   │   ├── controller/                 # MainMenuController, VisualizationController
        │   │   ├── view/                       # TreeRenderer
        │   │   ├── model/                      # Tree, TreeNode, TreeType, TreeFactory, 4 tree variants
        │   │   ├── constraint/                 # TreeConstraint, MaxChildrenConstraint, BalanceConstraint
        │   │   ├── operation/                  # Operation, 6 concrete operations, ExecutionStep, PseudoCode
        │   │   ├── traversal/                  # TraversalStrategy, DFSTraversal, BFSTraversal
        │   │   └── playback/                   # ExecutionPlayer, HistoryManager, TreeSnapshot, PlaybackState
        │   └── resources/view/                 # main-menu.fxml, visualization.fxml
        └── test/java/                          # JUnit 5 unit & integration tests
```

---

## How to Run & Test

### Prerequisites

* **JDK 21**
* **Maven 3.8+** (or VS Code with **Extension Pack for Java** / **Test Runner for Java**)

### Option 1: Using VS Code (No `mvn` in `PATH` required)

1. Open the repository root folder in VS Code and wait for `Java: Ready` in the bottom status bar.
2. Open `Project/src/main/java/app/Launcher.java` and click **Run** above `main(String[] args)` to launch the JavaFX application.
3. To run all unit and integration tests, open the **Testing** panel (beaker icon) and click **Run All Tests**.

### Option 2: Using Maven CLI

Run from the `Project/` directory:

```bash
cd Project
mvn test
mvn javafx:run
```
