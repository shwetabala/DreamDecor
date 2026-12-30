package com.example;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Handles user interaction, chat flow, and application stages for the DreamDecor application.
 */
public class ChatPanel extends BorderPane {
    private TextArea chatArea;
    private TextField inputField;
    private Button sendButton;

    private InteriorAI ai;
    private InventoryManager inventory;
    private FurnitureCatalog catalog;
    private ListPanel listPanel;
    private RoomPanel roomPanel;

    private int stage;

    private String roomType;
    private String roomDimensions;
    private String furnitureOptions;

    /**
     * Creates the chat panel and initializes the application workflow.
     *
     * @param ai AI handler used for furniture recommendations
     * @param inventory stores selected furniture items
     * @param listPanel displays selected furniture
     * @param roomPanel displays the room layout
     */
    public ChatPanel(InteriorAI ai, InventoryManager inventory, ListPanel listPanel, RoomPanel roomPanel) {
        this.ai = ai;
        this.inventory = inventory;
        this.listPanel = listPanel;
        this.roomPanel = roomPanel;
        this.catalog = new FurnitureCatalog();

        getStyleClass().add("chat-panel");

        stage = 0;

        setupComponents();
        setupLayout();
        setupActions();

        startConversation();
    }

    /**
     * Creates and initializes all UI components.
     */
    private void setupComponents() {
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);

        inputField = new TextField();
        inputField.setPromptText("Type here...");

        sendButton = new Button("Send");
    }

    /**
     * Arranges and positions UI components within the panel.
     */
    private void setupLayout() {

        setPadding(new Insets(10));
        setPrefWidth(430);

        setCenter(chatArea);

        HBox inputBox = new HBox(10);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        inputBox.getChildren().addAll(inputField, sendButton);

        setBottom(inputBox);
    }

    /**
     * Sets up button and keyboard input actions.
     */
    private void setupActions() {
        sendButton.setOnAction(e -> handleInput());
        inputField.setOnAction(e -> handleInput());
    }

    /**
     * Starts the initial conversation with the user.
     */
    private void startConversation() {
        addAIMessage("Welcome to DreamDecor!");
        addAIMessage("Enter your room dimensions.");
    }

    /**
     * Handles user text input from the input field.
     */
    private void handleInput() {
        String input = inputField.getText().trim();

        if (input.isEmpty()) {
            return;
        }

        addUserMessage(input);
        processInput(input);
        inputField.clear();
    }

    /**
     * Processes user input based on the current application stage.
     *
     * @param input user-entered text
     */
    private void processInput(String input) {

        // Stage 0 - Room Dimensions

        if (stage == 0) {
            roomDimensions = input;

            if (!roomDimensions.matches("\\d+\\s*x\\s*\\d+")) {
                addAIMessage("Please enter dimensions in the format: width x height");
                return;
            }

            try {
                String[] dimensions = roomDimensions.split("x");
                long width = Long.parseLong(dimensions[0].trim());
                long height = Long.parseLong(dimensions[1].trim());

                if (width > 35 || height > 38) {
                    addAIMessage("Room dimensions too large. Maximum is about 35 x 38 feet. Please enter again.");
                    return;
                }

                roomPanel.setupRoom((int) width, (int) height, "");

                addAIMessage(
                        "What type of room are you designing?\n" +
                                "A) Living Room\n" +
                                "B) Bedroom\n" +
                                "C) Office");

                stage = 1;

            } catch (Exception e) {
                addAIMessage("Please enter dimensions in the format: width x height");
            }

        }

        // Stage 1 - Room Type

        else if (stage == 1) {
            input = input.trim().toUpperCase();

            if (!input.equals("A") && !input.equals("B") && !input.equals("C")) {
                addAIMessage("Please choose only ONE room type: A, B, or C.");
                return;
            }

            roomType = input;
            roomPanel.setRoomType(roomType);

            try {
                furnitureOptions = ai.askAI(ai.buildFurniturePrompt(roomType, roomDimensions));
                addAIMessage("Choose furniture using letters.\n" + furnitureOptions);
                stage = 2;

            } catch (Exception e) {
                addAIMessage("Error generating furniture options.");
            }
        }

        // Stage 2 - Furniture Selection

        else if (stage == 2) {

            String[] letters = input.split(",");

            for (String letter : letters) {

                letter = letter.trim().toUpperCase();

                if (letter.length() == 0) {
                    continue;
                }

                char selectedLetter = letter.charAt(0);

                String[] lines = furnitureOptions.split("\n");

                for (String line : lines) {
                    line = line.trim();
                    if (line.startsWith(selectedLetter + ")")) {

                        try {
                            String dimensionPart = line.substring(line.indexOf("(") + 1, line.lastIndexOf(")"));
                            String furnitureName = line.substring(line.indexOf(")") + 1, line.indexOf("(")).trim();
                            String[] sizeParts = dimensionPart.split("x");
                            String widthText = sizeParts[0].replace("inch", "").replace("inches", "").trim();
                            String heightText = sizeParts[1].replace("inch", "").replace("inches", "").trim();
                            int width = Integer.parseInt(widthText);
                            int height = Integer.parseInt(heightText);

                            Furniture template = catalog.getFurnitureByName(furnitureName);
                            String imagePath = null;
                            if (template != null) {
                                imagePath = template.getImagePath();
                            }

                            Furniture furniture = new Furniture(furnitureName, height, width, roomType, imagePath);
                            inventory.addItem(furniture);
                            listPanel.addFurniture(furniture);
                            roomPanel.addFurniture(furniture);

                        } catch (Exception e) {
                            addAIMessage("Error reading furniture dimensions.");
                        }
                    }
                }
            }

            addAIMessage("Furniture added.\n" + "Add more items or press Submit when done.");
        }

        // STAGE 3 - User Preferences & Links

        else if (stage == 3) {
            try {
                String links = ai.buildTheLinks(roomPanel.getFurnitureList(), input);
                addAIMessage("Here are your furniture links:\n" + links);
            } catch (Exception e) {
                addAIMessage("Error generating links.");
            }
            stage = 4;
        }
    }

    /**
     * Transitions the application into the preference-input stage (stage 3).
     */
    public void beginPreferencesStage() {
        stage = 3;
        addAIMessage("Do you have any preferences?\n" + "Example: I want the sofa to be pink.");
    }

    /**
     * Displays a user message in the chat area.
     *
     * @param message user message text
     */
    private void addUserMessage(String message) {
        chatArea.appendText("You: " + message + "\n\n");
    }

    /**
     * Displays an AI message in the chat area.
     *
     * @param message AI message text
     */
    private void addAIMessage(String message) {
        chatArea.appendText("AI: " + message + "\n\n");
    }
}
