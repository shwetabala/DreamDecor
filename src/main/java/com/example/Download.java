package com.example;
import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

/**
 * Exports selected furniture items and furniture links to a downloadable text file.
 */
public class Download {
    
    /**
     * Saves furniture selections and links to a text file in the user's Downloads folder.
     *
     * @param finalItems selected furniture items
     * @param links furniture product links
     */
    public static void exportFile(ArrayList<Furniture> finalItems, String links) 
    {

        File file = new File(System.getProperty("user.home") + "/Downloads/DreamDecor.txt");
        System.out.println(file.getAbsolutePath());

        StringBuilder sb = new StringBuilder();
        sb.append("Your DreamDecor Items: \n");
        for(int i = 0; i < finalItems.size();i++)
        {
            Furniture current = finalItems.get(i);
            sb.append("Item #" + (i + 1) + ": " + current.toString() + "\n");
        }
        System.out.println(" " + "\n");
        
        sb.append("Your DreamDecor links: " + "\n");
        String[] linkText = links.split("\\n");

        for (int i = 0; i < linkText.length; i++) 
        {
            String link = linkText[i].trim();
            if (!link.isEmpty()) 
            {
                sb.append("Link #" + (i+1) + ": " + link + "\n");
            }
        }
        try
        {
            PrintWriter writer = new PrintWriter(file);
            writer.write(sb.toString());
            writer.close();
            System.out.println("Your file has been saved, you can exit now.");
        } 
        catch (FileNotFoundException e) 
        {
            System.out.println("Sorry file was not saved, an error has occured.");
            e.printStackTrace();
        }
    }
}
