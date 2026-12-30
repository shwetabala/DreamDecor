package com.example;
import java.util.*;

/**
 * Manages the collection of furniture items currently selected by the user.
 */
public class InventoryManager 
{
    private ArrayList<Furniture> items;

    /**
     * Creates an empty inventory manager.
     */
    public InventoryManager()
    {
        this.items = new ArrayList<>();
    }

    /**
     * Adds a furniture item to the inventory.
     *
     * @param item furniture item to add
     */
    public void addItem(Furniture item)
    {
        items.add(item);
    }

    /**
     * Removes a furniture item from the inventory.
     *
     * @param item furniture item to remove
     */
    public void removeItem(Furniture item)
    {
       items.remove(item);
    }

    /**
     * Clears all furniture items from the inventory.
     */
    public void clearRoom()
    {
        items.clear();
    }

    /**
     * Returns all furniture items currently
     * stored in the inventory.
     *
     * @return furniture item list
     */
    public ArrayList<Furniture> getList()
    {
        return items;
    } 
}