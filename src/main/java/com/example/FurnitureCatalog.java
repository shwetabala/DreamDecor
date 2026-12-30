package com.example;
import java.util.*;

/**
 * Stores furniture data and allows for furniture lookup.
 */
public class FurnitureCatalog 
{
    private HashMap<String, ArrayList<Furniture>> categoryMap;

    /**
     * Creates the furniture catalog and loads predefined furniture data.
     */
    public FurnitureCatalog()
    {
        categoryMap = new HashMap<>();
        loadCategory();
    }

    /**
     * Loads furniture items and their associated metadata into the catalog.
     */
    public void loadCategory()
    {
        ArrayList<Furniture> LivingRoom = new ArrayList<>();
        LivingRoom.add(new Furniture("Sofa", 40, 84, "A", "/Placeholder_Images/Sofas.jpg"));
        LivingRoom.add(new Furniture("Tv", 32, 165, "A", "/Placeholder_Images/TV.png"));
        LivingRoom.add(new Furniture("Armchair", 32, 34, "A", "/Placeholder_Images/Armchair.png"));
        LivingRoom.add(new Furniture("Table", 60, 36, "A", "/Placeholder_Images/Table.png"));
        LivingRoom.add(new Furniture("Beanbag", 36, 36, "A", "/Placeholder_Images/Beanbag.png"));
        ArrayList<Furniture> BedRoom = new ArrayList<>();
        BedRoom.add(new Furniture("Bed", 80, 60, "B", "/Placeholder_Images/Bed.png"));
        BedRoom.add(new Furniture("Tv", 32, 165, "B", "/Placeholder_Images/TV.png"));
        BedRoom.add(new Furniture("Armchair", 70, 43, "B", "/Placeholder_Images/Armchair.png"));
        BedRoom.add(new Furniture("Clothing Drawers", 30, 20, "B", "/Placeholder_Images/ClothingDrawers.jpeg"));
        BedRoom.add(new Furniture("Nightstand", 28, 24, "B", "/Placeholder_Images/Nightstand.png"));
        BedRoom.add(new Furniture("Bookshelf", 36, 30, "B", "/Placeholder_Images/Bookshelf.jpeg"));
        ArrayList<Furniture> OfficeRoom = new ArrayList<>();
        OfficeRoom.add(new Furniture("Desk", 30, 57, "C", "/Placeholder_Images/Desk.png"));
        OfficeRoom.add(new Furniture("Chair", 60, 34, "C", "/Placeholder_Images/Chair.jpeg"));
        OfficeRoom.add(new Furniture("Bookshelf", 36, 30, "C", "/Placeholder_Images/Bookshelf.jpeg"));
        OfficeRoom.add(new Furniture("Filing Cabinet", 28, 16, "C", "/Placeholder_Images/FilingCabinet.png"));
        categoryMap.put("A", LivingRoom);
        categoryMap.put("B", BedRoom);
        categoryMap.put("C", OfficeRoom);
    }

    /**
     * Retrieves a furniture item by name.
     *
     * @param name furniture name
     * @return matching furniture object, or null if not found
     */
    public Furniture getFurnitureByName(String name) {
        name = name.replace(" ", "").toLowerCase();
        for(ArrayList<Furniture> list : categoryMap.values()) {
            for(Furniture furn : list) {
                String current = furn.getName().replace(" ", "").toLowerCase();
                if(current.equals(name)) {
                    return new Furniture(furn.getName(), furn.getHeight(), furn.getWidth(), furn.roomtype, furn.getImagePath());
                }
            }
        }
        return null;
    }
}
