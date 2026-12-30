package com.example;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main entry point for the DreamDecor application.
 * Initializes all UI panels and launches the JavaFX interface.
 */
public class DreamDecor extends Application {
    
    /**
     * Starts the DreamDecor application and sets up the main application window.
     *
     * @param primaryStage primary JavaFX application stage
     */
    public void start(Stage primaryStage) {
        InteriorAI ai = new InteriorAI();
        InventoryManager inventory = new InventoryManager();
        RoomPanel roomPanel = new RoomPanel();
        ListPanel listPanel = new ListPanel(roomPanel);

        ChatPanel chatPanel = new ChatPanel(ai, inventory, listPanel, roomPanel);
        listPanel.setChatPanel(chatPanel);

        BorderPane root = new BorderPane();
        root.setLeft(roomPanel);
        BorderPane.setMargin(roomPanel, new Insets(0, 15, 0, 0));
        VBox listContainer = new VBox(listPanel);
        listContainer.setPadding(new Insets(15, 15, 0, 15));
        root.setCenter(listContainer);
        root.setRight(chatPanel);

        Scene scene = new Scene(root, 1400, 800);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setTitle("DreamDecor");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}