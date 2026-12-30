package com.example;
import java.util.*;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

/**
 * Displays selected furniture items, manages link input, and handles file download functionality.
 */
public class ListPanel extends VBox {
    private VBox contentBox;
    private Button actionButton;
    private ArrayList<Furniture> furnitureList;
    private ArrayList<String> links;
    private RoomPanel roomPanel;
    private ChatPanel chatPanel;
    private TextArea linkArea;

    /**
     * Creates the list panel and initializes layout settings.
     *
     * @param panel room panel used for furniture display updates
     */
    public ListPanel(RoomPanel panel) {
        furnitureList = new ArrayList<>();
        links = new ArrayList<>();
        this.roomPanel = panel;
        setSpacing(10);
        setPrefWidth(250);
        setPadding(new Insets(10, 10, 10, 15));
        getStyleClass().add("list-panel");
        Label titleLabel = new Label("List");
        contentBox = new VBox();
        contentBox.setSpacing(8);
        actionButton = new Button("Submit");
        setupSubmitBehavior();
        getChildren().addAll(titleLabel, contentBox, actionButton);
    }

     /**
     * Adds a furniture item to the checklist display.
     *
     * @param furniture furniture item to add
     */
    public void addFurniture(Furniture furniture) {
        furnitureList.add(furniture);
        String displayText = furniture.getName() + " (" + furniture.getWidth() + " x " + furniture.getHeight() + ")";
        
        CheckBox furnitureCheckBox = new CheckBox(displayText);
        furnitureCheckBox.setSelected(true);
        furnitureCheckBox.setOnAction(event -> {    
            if (furnitureCheckBox.isSelected()) {
                roomPanel.addFurniture(furniture);
            } else {
                roomPanel.removeFurniture(furniture);
            }
        });

        contentBox.getChildren().add(furnitureCheckBox);
    }

    /**
     * Configures the submit button behavior.
     */
    public void setupSubmitBehavior() {
        actionButton.setOnAction(event -> {
            if (chatPanel != null) {
                chatPanel.beginPreferencesStage();
            }
            switchToLinkMode();
        });
    }

    /**
     * Switches the panel from furniture-selection mode to furniture-link input mode.
     */
    public void switchToLinkMode() {
        contentBox.getChildren().clear();
        actionButton.setText("Download");
        Label instructionLabel = new Label("Paste your selected links below:");
        contentBox.getChildren().add(instructionLabel);
        addLinkField();
        setupDownloadBehavior();
    }

    /**
     * Adds a text area for furniture link input.
     */
    public void addLinkField() {
        linkArea = new TextArea();
        linkArea.setPromptText("Paste furniture links here");
        linkArea.setWrapText(true);
        linkArea.textProperty().addListener((obs, oldText, newText) -> {
            int lines = newText.split("\n").length;
            int rows = Math.min(lines + 1, 15);
            linkArea.setPrefRowCount(rows);
        });
        contentBox.getChildren().add(linkArea);
    }

    /**
     * Configures download button behavior and exports furniture links to a file.
     */
    public void setupDownloadBehavior() {
        actionButton.setOnAction(event -> {
            links.clear();
            for (int i = 0; i < contentBox.getChildren().size(); i++) {
                if (contentBox.getChildren().get(i) instanceof TextArea) {
                    TextArea area = (TextArea) contentBox.getChildren().get(i);
                    String text = area.getText();
                    if (!text.isEmpty()) {
                        links.add(text);
                    }
                }
            }
            Download.exportFile(roomPanel.getFurnitureList(), linkArea.getText());
        });
    }

    /**
     * Sets the chat panel reference.
     *
     * @param chatPanel chat panel used for stage transitions
     */
    public void setChatPanel(ChatPanel chatPanel) {
        this.chatPanel = chatPanel;
    }

    /**
     * Returns the list of selected furniture items.
     *
     * @return furniture list
     */
    public ArrayList<Furniture> getFurnitureList() {
        return furnitureList;
    }

    /**
     * Returns the list of furniture links.
     *
     * @return link list
     */
    public ArrayList<String> getLinks() {
        return links;
    }

    /**
     * Returns the main action button.
     *
     * @return action button
     */
    public Button getActionButton() {
        return actionButton;
    }
}