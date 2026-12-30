package com.example;
import java.util.*;

/**
 * main ai class only used for debugging the InteriorAI class
 */
public class mainAI {
    public static void main(String[] args) throws Exception {
		Scanner scan = new Scanner(System.in);
		InteriorAI ai = new InteriorAI();
		System.out.println("Hello User! Welcome to InteriorAI MAIN TESTING");
		System.out.println("Dimensions?");
		String dimensions = scan.nextLine();
		System.out.println("Type of Room?");
		String roomType = scan.nextLine();
		String furniturePrompt = ai.buildFurniturePrompt(roomType, dimensions);
		System.out.println("--- GROQ AI TESTING PART 1 ---");
		String groqLayoutResponse = ai.askAI(furniturePrompt);
		System.out.println(groqLayoutResponse);
		System.out.println();
		ArrayList<Furniture> list = new ArrayList<Furniture>();
		Furniture object1 = new Furniture("sofa", 14, 12, "B", null);
		Furniture object2 = new Furniture("bed",15,13,"b",null);
		list.add(object1);
		list.add(object2);
		String preferences = "I want both in pink";
		String links = ai.buildTheLinks(list,preferences);
		System.out.println();
		System.out.println("--- BRAVE AI TESTING ---");
		System.out.println(links);
		scan.close();

	}
}
