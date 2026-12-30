package com.example;

/**
 * Represents a furniture item with dimensions, position, rotation, and image data.
 */
public class Furniture {

    String name, roomtype;
    int height, width;
    int x, y, rotation;
    String imagePath;

    /**
     * Creates a furniture object with the specified properties.
     *
     * @param name furniture name
     * @param height furniture height in inches
     * @param width furniture width in inches
     * @param roomtype room category associated with the furniture
     * @param imagePath image file path for rendering
     */
    public Furniture(String name, int height, int width, String roomtype, String imagePath) 
    {
        this.name = name;
        this.height = height;
        this.width = width;
        this.roomtype = roomtype;
        this.imagePath = imagePath;
        x = 0;
        y = 0;
        rotation = 0;
    }

    /**
     * Sets the x-coordinate of the furniture item.
     *
     * @param x x-coordinate position
     */
    public void setX(int x)
    {
        this.x = x;
    }

    /**
     * Sets the y-coordinate of the furniture item.
     *
     * @param y y-coordinate position
     */
    public void setY(int y)
    {
        this.y = y;
    }

    /**
     * Sets the rotation angle of the furniture item.
     *
     * @param rotation rotation angle in degrees
     */
    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    /**
     * Returns the furniture name.
     *
     * @return furniture name
     */
    public String getName()
    {
        return name;
    }

    /**
     * Returns the image path used for rendering.
     *
     * @return image path
     */
    public String getImagePath()
    {
        return imagePath;
    }

    /**
     * Returns the furniture width.
     *
     * @return furniture width
     */
    public int getWidth()
    {
        return width;
    }

    /**
     * Returns the furniture height.
     *
     * @return furniture height
     */
    public int getHeight()
    {
        return height;
    }

    /**
     * Returns the x-coordinate position.
     *
     * @return x-coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the y-coordinate position.
     *
     * @return y-coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Returns the current rotation angle.
     *
     * @return rotation angle
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * Returns a formatted string representation of the furniture item.
     *
     * @return formatted furniture description
     */
    public String toString()
    {
        return name + " (" + height + " x " + width + " in)";
        
    }
}
