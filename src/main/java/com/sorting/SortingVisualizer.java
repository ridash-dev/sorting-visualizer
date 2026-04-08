package com.sorting;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.Random;

/**
 * Main JavaFX application class for the Sorting Visualizer.
 * Provides a simple, beginner-friendly UI with no complex animations.
 */
public class SortingVisualizer extends Application {

    private TextField inputField;
    private ComboBox<String> algorithmComboBox;
    private TextArea outputArea;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Sorting Visualizer (Beginner Friendly)");

        // 1. Create UI Elements
        Label instructionsLabel = new Label("Enter numbers (comma-separated):");
        
        // Input text field with some default numbers for easier testing
        inputField = new TextField("5, 3, 1, 4, 2");
        inputField.setPromptText("e.g. 5, 3, 1, 4");
        inputField.setPrefWidth(200);
        
        Label algoLabel = new Label("Select Algorithm:");
        
        // Dropdown for algorithm selection
        algorithmComboBox = new ComboBox<>();
        algorithmComboBox.getItems().addAll("Bubble Sort", "Selection Sort", "Insertion Sort");
        algorithmComboBox.setValue("Bubble Sort"); // Default selection

        Button randomBtn = new Button("Random Input");
        randomBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");

        Button startButton = new Button("Start Sorting");
        // Style the button slightly for visibility
        startButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");

        // Text area to show the steps - make it uneditable so user can't mess up output
        outputArea = new TextArea();
        outputArea.setEditable(false);
        // Use monospace font to align elements nicely
        outputArea.setFont(Font.font("Monospaced", 14));
        
        // Make it stretch across the window
        VBox.setVgrow(outputArea, Priority.ALWAYS);

        // 2. Setup Actions for Buttons
        randomBtn.setOnAction(e -> {
            Random rand = new Random();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                sb.append(rand.nextInt(1000) + 1);
                if (i < 9) sb.append(", ");
            }
            inputField.setText(sb.toString());
            outputArea.setText("Generated random hard array!");
        });
        
        startButton.setOnAction(e -> handleSort());

        // 3. Layout setup (HBox for top controls, VBox for main screen)
        // HBox will hold the controls horizontally
        HBox topLayout = new HBox(15); // 15px spacing between elements
        topLayout.setPadding(new Insets(10));
        topLayout.setAlignment(Pos.CENTER_LEFT);
        topLayout.getChildren().addAll(
            instructionsLabel, inputField, randomBtn,
            algoLabel, algorithmComboBox, 
            startButton
        );

        // VBox will hold the Top Layout and the Output Area vertically
        VBox mainLayout = new VBox(10); // 10px spacing
        mainLayout.setPadding(new Insets(15));
        mainLayout.getChildren().addAll(topLayout, outputArea);

        // 4. Create Scene and show Window
        Scene scene = new Scene(mainLayout, 900, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Handles the event when the "Start Sorting" button is clicked.
     * It validates the input, measures the sorting time, and updates the UI.
     */
    private void handleSort() {
        String inputText = inputField.getText();
        
        // Clear previous output
        outputArea.clear();
        
        // Input validation
        if (inputText == null || inputText.trim().isEmpty()) {
            outputArea.setText("Please enter some numbers.");
            return;
        }

        int[] array;
        try {
            // Split by comma, remove leading/trailing spaces, and convert to integer array
            String[] stringTokens = inputText.split(",");
            array = new int[stringTokens.length];
            for (int i = 0; i < stringTokens.length; i++) {
                array[i] = Integer.parseInt(stringTokens[i].trim());
            }
        } catch (NumberFormatException e) {
            outputArea.setText("Invalid input! Please ensure you enter valid integers separated by commas (e.g. 5, 3, 1, 4).");
            return;
        }

        String selectedAlgorithm = algorithmComboBox.getValue();
        String stepsText = "";
        long startTime = 0;
        long endTime = 0;

        try {
            // Measure time and call appropriate algorithm from SortingAlgorithms class
            if ("Bubble Sort".equals(selectedAlgorithm)) {
                startTime = System.nanoTime();
                stepsText = SortingAlgorithms.bubbleSort(array);
                endTime = System.nanoTime();
            } else if ("Selection Sort".equals(selectedAlgorithm)) {
                startTime = System.nanoTime();
                stepsText = SortingAlgorithms.selectionSort(array);
                endTime = System.nanoTime();
            } else if ("Insertion Sort".equals(selectedAlgorithm)) {
                startTime = System.nanoTime();
                stepsText = SortingAlgorithms.insertionSort(array);
                endTime = System.nanoTime();
            }
        } catch (Exception e) {
            outputArea.setText("An error occurred during sorting: " + e.getMessage());
            return;
        }

        // Calculate time taken
        long timeTakenNano = endTime - startTime;
        double timeTakenMs = timeTakenNano / 1_000_000.0; // Convert nanoseconds to milliseconds

        // Build the final output text
        StringBuilder finalOutput = new StringBuilder();
        finalOutput.append("--- ").append(selectedAlgorithm).append(" ---\n\n");
        finalOutput.append(stepsText);
        finalOutput.append("\n==========================================\n");
        finalOutput.append("Time taken: ").append(timeTakenNano).append(" nanoseconds (")
                   .append(String.format("%.4f", timeTakenMs)).append(" milliseconds)");

        finalOutput.append("\nTime Complexity: ");
        if ("Bubble Sort".equals(selectedAlgorithm)) {
            finalOutput.append("O(n^2)");
        } else if ("Selection Sort".equals(selectedAlgorithm)) {
            finalOutput.append("O(n^2)");
        } else if ("Insertion Sort".equals(selectedAlgorithm)) {
            finalOutput.append("O(n^2) worst, O(n) best");
        }

        // Display results in the TextArea
        outputArea.setText(finalOutput.toString());
    }

    public static void main(String[] args) {
        // Launch the JavaFX application
        launch(args);
    }
}
