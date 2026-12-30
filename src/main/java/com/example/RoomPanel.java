package com.example;
import java.util.*;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Displays the room layout and handles furniture rendering, movement, and rotation.
 */
public class RoomPanel extends Pane {
    private final int displayWidth = 700;
    private final int displayHeight = 760;
    private final int PIXELS_PER_FOOT = 20;
    private int roomWidth;
    private int roomHeight;
    private double roomDrawWidth;
    private double roomDrawHeight;
    private double roomX;
    private double roomY;
    private String roomType;
    private Furniture selectedFurniture;
    private ArrayList<Furniture> furnitureList;

    /**
     * Creates the room panel and initializes room rendering
     * and movement controls.
     */
    public RoomPanel() {
        furnitureList = new ArrayList<>();
        setPrefSize(displayWidth, displayHeight);
        setFocusTraversable(true);
        drawRoom();
        enableMovement();
    }

    /**
     * Sets up room dimensions and redraws the room.
     *
     * @param width room width in feet
     * @param height room height in feet
     * @param roomType selected room type
     */
    public void setupRoom(int width, int height, String roomType) {
        roomWidth = width;
        roomHeight = height;
        roomDrawWidth = roomWidth * PIXELS_PER_FOOT;
        roomDrawHeight = roomHeight * PIXELS_PER_FOOT;
        this.roomType = roomType;
        redrawRoom();
    }

    /**
     * Draws the room workspace and room boundaries.
     */
    public void drawRoom() {
        Rectangle workspace = new Rectangle(15, 15, 700, 760);
        workspace.setFill(Color.web("#d9edf4"));
        workspace.setArcWidth(30);
        workspace.setArcHeight(30);
        workspace.setStroke(Color.web("#4a5568"));
        workspace.setStrokeWidth(2);

        getChildren().add(workspace);

        if (roomWidth == 0 || roomHeight == 0) {
            return;
        }

        roomX = 15 + (700 - roomDrawWidth) / 2;
        roomY = 15 + (760 - roomDrawHeight) / 2;

        Rectangle actualRoom = new Rectangle(roomX, roomY, roomDrawWidth, roomDrawHeight);

        actualRoom.setFill(Color.WHITE);
        actualRoom.setStroke(Color.web("#4a5568"));
        actualRoom.setStrokeWidth(2);

        getChildren().add(actualRoom);
    }

    /**
     * Adds furniture to the room and assigns
     * an initial position.
     *
     * @param furniture furniture item to add
     */
    public void addFurniture(Furniture furniture) {
        int offset = furnitureList.size() * 20;
        furniture.setX((int) (roomX + 40 + offset));
        furniture.setY((int) (roomY + 40 + offset));
        furnitureList.add(furniture);
        drawFurniture(furniture);
    }

    /**
     * Removes furniture from the room.
     *
     * @param furniture furniture item to remove
     */
    public void removeFurniture(Furniture furniture) {
        furnitureList.remove(furniture);
        redrawRoom();
    }

    /**
     * Clears and redraws the room and all furniture items.
     */
    public void redrawRoom() {
        getChildren().clear();
        drawRoom();
        for (int i = 0; i < furnitureList.size(); i++) {
            drawFurniture(furnitureList.get(i));
        }
    }

    /**
     * Draws a furniture item inside the room display.
     *
     * @param furniture furniture item to render
     */
    public void drawFurniture(Furniture furniture) {
        int drawWidth = (int)((furniture.getWidth() / 12.0) * PIXELS_PER_FOOT);
        int drawHeight = (int)((furniture.getHeight() / 12.0) * PIXELS_PER_FOOT);
        Image image = new Image(getClass().getResourceAsStream(furniture.getImagePath()));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(drawWidth);
        imageView.setFitHeight(drawHeight);
        imageView.setLayoutX(furniture.getX());
        imageView.setLayoutY(furniture.getY());
        imageView.setRotate(furniture.getRotation());
        
        imageView.setOnMouseClicked(event -> {
            selectedFurniture = furniture;
            requestFocus();
        });
        
        getChildren().add(imageView);
    }

    /**
     * Enables keyboard-based furniture movement and rotation.
     */
    public void enableMovement() {
        setOnKeyPressed(event -> {
            event.consume();
            if (selectedFurniture == null) {
                return;
            }

            int moveAmount = 5;

            int furnitureWidth = (int)((selectedFurniture.getWidth() / 12.0) * PIXELS_PER_FOOT);
            int furnitureHeight = (int)((selectedFurniture.getHeight() / 12.0) * PIXELS_PER_FOOT);
            int newX = selectedFurniture.getX();
            int newY = selectedFurniture.getY();
            
            switch(event.getCode()) {
                case LEFT:
                    newX -= moveAmount;
                    if (newX >= roomX) {
                        selectedFurniture.setX(newX);
                    }
                    break;

                case RIGHT:
                    newX += moveAmount;
                    if (newX + furnitureWidth <= roomX + roomDrawWidth) {
                        selectedFurniture.setX(newX);
                    }
                    break;

                case UP:
                    newY -= moveAmount;
                    if (newY >= roomY) {
                        selectedFurniture.setY(newY);
                    }
                    break;

                case DOWN:
                    newY += moveAmount;
                    if (newY + furnitureHeight <= roomY + roomDrawHeight) {
                        selectedFurniture.setY(newY);
                    }
                    break;
                
                case R:
                    if (event.isShiftDown()) {
                        selectedFurniture.setRotation((selectedFurniture.getRotation() - 10 + 360) % 360);
                    } else {
                        selectedFurniture.setRotation((selectedFurniture.getRotation() + 10) % 360);
                    }
                    break;

                default:
                    break;
            }
            
            redrawRoom();
        });
    }

    /**
     * Sets the room type.
     *
     * @param roomType selected room type
     */
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    } 

    /**
     * Returns the room width.
     *
     * @return room width
     */
    public int getRoomWidth() {
        return roomWidth;
    }

    /**
     * Returns the room height.
     *
     * @return room height
     */
    public int getRoomHeight() {
        return roomHeight;
    }

    /**
     * Returns the room type.
     *
     * @return room type
     */
    public String getRoomType() {
        return roomType;
    }

    /**
     * Returns the currently selected furniture item.
     *
     * @return selected furniture
     */
    public Furniture getSelectedFurniture() {
        return selectedFurniture;
    }

    /**
     * Returns all furniture currently in the room.
     *
     * @return furniture list
     */
    public ArrayList<Furniture> getFurnitureList() {
        return furnitureList;
    }

}
