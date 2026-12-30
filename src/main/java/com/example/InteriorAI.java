package com.example;

import java.util.*;
import java.net.http.*; // client and request
import java.io.IOException;
import java.net.URI; // URL --> destination for request
import java.net.URLEncoder;

//json imports
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class InteriorAI {

	// fields
	private static HttpClient client = HttpClient.newHttpClient(); // make a new client object
	private static String api_key = "YOUR_GROQ_API_KEY_HERE"; // apikey groq
	private static HttpClient clientSearch = HttpClient.newHttpClient(); // make another new client object
	private static String api_key_search = "YOUR_BRAVE_API_KEY_HERE"; // apikey brave

	/** purpose: Extracts and parses AI's HttpResponse
	 * 
	 * @param response is the HttpResponse given in the askAI() method
	 * @return the parsed version of the AI response
	 * @throws ParseException thrown to handle issues when trying to turn JSON text into Java object
	 * @throws InterruptedException thrown to handle when program was interrupted while waiting for something to finish
	 * @throws IOException thrown to handle when something went wrong with input/output
	 */

	public String extractJSON(HttpResponse<String> response) throws ParseException, InterruptedException, IOException {
		JSONParser parser = new JSONParser();
		if (response.statusCode() == 200) { // no issues
			JSONObject test = (JSONObject) parser.parse(response.body());
			JSONArray array = (JSONArray) test.get("choices");
			if (array == null || array.isEmpty()) 
				return "";
			JSONObject choice0 = (JSONObject) array.get(0);
			JSONObject message = (JSONObject) choice0.get("message");
			String contentprev = (String) message.get("content");
			if (contentprev == null) return "";
			return contentprev.replace("\u202F", " ").replace("\u00A0", " ")
        		.replace("×", "x").replace("**", "");
		}
		return "";
	}

	/**
	 * purpose: Communicates with the Groq AI using an api key and http requests
	 * 
	 * @param prompt is the prompt the user can ask the AI (Groq)
	 * @return a string that is the AI's response
	 * @throws ParseException thrown to handle issues when trying to turn JSON text into Java object
	 * @throws InterruptedException thrown to handle when program was interrupted while waiting for something to finish
	 * @throws IOException thrown to handle when something went wrong with input/output
	 */

	public String askAI(String prompt) throws ParseException, InterruptedException, IOException {

		/*
		 * message in json formatting to allow variable
		 * temperature --> controls the style of AI responses
		 * String.format --> allows placeholder values using %s tags
		 */

		String body = String.format("""
				{
				  "model": "openai/gpt-oss-120b",
				  "temperature": 0.1,
				  "messages": [
				    {
				      "role": "user",
				      "content": "%s"
				    }
				  ]
				}
				""", prompt);

		/*
		 * request: url destination, 2 headers (json + key), Post because it is sending
		 * body to Groq, and build the request
		 */

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
				.header("Authorization", "Bearer " + api_key).header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body)).build();

		// gets response from the request
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		// print response body

		String result = extractJSON(response);
		if (result != null && !result.isEmpty())
    		return result;

		// incase the call does not work, try again 2 more times
		for (int t = 0; t < 2; t++) {
			HttpResponse<String> responseAgain = client.send(request, HttpResponse.BodyHandlers.ofString());
			result = extractJSON(responseAgain);
			if (result != null && !result.isEmpty())
				return result;
		}

		// print out the correct error message if code does not work
		int code = response.statusCode();
		System.out.println(checkForErrors(code));
		return "";
	}

	/**
	 * purpose: Extracts and parses Search AI's HttpResponse
	 * 
	 * @param response is the HttpResponse given in the askSearchAI() method
	 * @return the parsed version of the Search AI response
	 * @throws ParseException thrown to handle issues when trying to turn JSON text into Java object
	 * @throws InterruptedException thrown to handle when program was interrupted while waiting for something to finish
	 * @throws IOException thrown to handle when something went wrong with input/output
	 */

	public String extractSearchJSON(HttpResponse<String> response)
			throws ParseException, InterruptedException, IOException {
		JSONParser parser = new JSONParser();
		if (response.statusCode() == 200) { // all good
			JSONObject test = (JSONObject) parser.parse(response.body());
			JSONObject web = (JSONObject) (test.get("web"));
			if (web == null)
				return "No web section found.";
			JSONArray array = (JSONArray) web.get("results"); // results array
			if (array == null || array.isEmpty()) {
				return "No web results found.";
			}
			for (int i = 0; i < array.size(); i++) {
				JSONObject item = (JSONObject) array.get(i);
				String title = (String) item.get("title");
				String url2 = (String) item.get("url");
				if (url2 == null)
					continue; // processes other links if one is bad ***
				if ((url2.contains("/dp/") || url2.contains("/p/") || url2.contains("/ip/") // filtering product pages
						|| url2.contains("/product/"))
						&& (url2.contains("amazon.com") || url2.contains("wayfair.com")
								|| url2.contains("ikea.com") || url2.contains("walmart.com")
								|| url2.contains("target.com"))) {
					return title + " - " + url2;
				}
			}
			JSONObject top = (JSONObject) array.get(0); // worst case choose first one
			return top.get("title") + " - " + top.get("url");
		}
		return "";
	}

	/**
	 * purpose: Communicates with the Search AI (Brave) using an api key and http requests
	 * 
	 * @param prompt is the prompt to ask the Search AI (Brave)
	 * @return the Search AI response (to be used when asking for product links)
	 * @throws ParseException thrown to handle issues when trying to turn JSON text into Java object
	 * @throws InterruptedException thrown to handle when program was interrupted while waiting for something to finish
	 * @throws IOException thrown to handle when something went wrong with input/output
	 */

	public String askSearchAI(String prompt) throws ParseException, InterruptedException, IOException {

		/*
		 * request: url destination, 1 header, get because it is retrieving a webpage
		 * url encoder: makes sure spaces arent in the link that it is trying to search
		 */

		String url = "https://api.search.brave.com/res/v1/web/search?q=" + URLEncoder.encode(prompt, "UTF-8");

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url))
				.header("X-Subscription-Token", api_key_search).GET().build();

		// gets response from the request
		HttpResponse<String> response = clientSearch.send(request, HttpResponse.BodyHandlers.ofString());

		// parser and response parsing
		String result = extractSearchJSON(response);
		if (result != null && !result.isEmpty())
    		return result;
		// incase the call does not work, try again 2 more times
		for (int t = 0; t < 2; t++) {
			HttpResponse<String> responseAgain = clientSearch.send(request, HttpResponse.BodyHandlers.ofString());
			result = extractSearchJSON(responseAgain);
			if (result != null && !result.isEmpty())
    			return result;
		}
		// print out the correct error message
		int code = response.statusCode();
		System.out.println(checkForErrors(code));
		return "";
	}

	/**
	 * purpose: Generates a prompt to ask Groq AI for the purpose of generating furniture options for the user to
	 * initially select
	 * 
	 * @param roomType   is the roomType the user selected
	 * @param dimensions is the dimensions of the room the user selects
	 * @return a prompt to ask Groq AI
	 */

	public String buildFurniturePrompt(String roomType, String dimensions) {
		String list = "";

		if (roomType.equals("A") || roomType.equals("a")) {
			roomType = "Living Room";
			list = "arm chair, beanbag, chairs, bookshelf, sofas, tables, TV";
		} else if (roomType.equals("B") || roomType.equals("b")) {
			roomType = "Bed Room";
			list = "beds, clothing drawers, nightstand, TV";
		} else if (roomType.equals("C") || roomType.equals("c")) {
			roomType = "Office Room";
			list = "book shelf, chairs, desks, filing cabinet, night stand, tables";
		}

		return "Generate up to 8 furniture options that would nicely fit in a " + roomType + " of  dimensions" +
				"in square feet " + dimensions + ". The only furniture options you can generate are " + list
				+ ". Each must include " +
				"only the name and dimensions of the item. Return in an alphabetiezed list format. EG: A) Sofa (30 inch x 40 inch) "
				+ "B) Beanbag (50 inch x 50 inch) etc. for a living room. "
				+ "Plain text only, one item per line, no tables and no intro. Whole numbers only. "
				+ "Write Sofa, Table, Chair, Bed and Desk in the singular.";
	}

	/**
	 * purpose: Builds the final set of the links the user can download for purchase
	 * 
	 * @param items is the items that the user has in their list
	 * @param preferences are the preferences the user wants
	 * @return links that the user can use to buy the desired products
	 * @throws ParseException thrown to handle issues when trying to turn JSON text into Java object
	 * @throws InterruptedException thrown to handle when program was interrupted while waiting for something to finish
	 * @throws IOException thrown to handle when something went wrong with input/output
	 */

	public String buildTheLinks(ArrayList<Furniture> items, String preferences)
			throws ParseException, InterruptedException, IOException {

		String links = "";
		int count = 1;
		for (int i = 0; i < items.size(); i++) {
			String prompt = askAI("Generate a search query for a search AI to get the exact PRODUCT link for a "
					+ items.get(i).getName() + " with these dimensions: " + items.get(i).getHeight() + "x"
					+ items.get(i).getWidth() + " . Ignore any preference that is about a different piece of furniture. Preferences: " + preferences
					+ ". Return ONLY ONE search query. no explaination. no punctuation. no quotes. preferably from amazon or trusted pages");
			links += count + ")   " + askSearchAI(prompt) + "\n";
			count++;
		}
		return links;
	}

	/**
	 * purpose: Checks for error in the AI and returns the specific error type along with likely issue
	 * 
	 * @param statusCode is the current status code of the AI if it is not 200
	 * @return the error the AI says
	 */
	public String checkForErrors(int statusCode) {
		if (statusCode == 400) {
			return "ERROR 400: Bad Request --> (Your request body/URL could be formatted wrong)";
		} else if (statusCode == 401) {
			return "ERROR 401: Unauthorized --> (API key unauthorized)";
		} else if (statusCode == 403) {
			return "ERROR 403: Forbidden --> (Key exists but lacks permission or quota issue)";
		} else if (statusCode == 404) {
			return "ERROR 404: Not found --> (Wrong endpoint URL)";
		} else if (statusCode == 408) {
			return "ERROR 408: Timeout --> (Request took too long)";
		} else if (statusCode == 429) {
			return "ERROR 429: Too Many Requests --> (Rate limit exceeded)";
		} else if (statusCode == 500) {
			return "ERROR 500: Internal Server Error --> (Their server broke)";
		} else if (statusCode == 502) {
			return "ERROR 502: Bad Gateway --> (Try again)";
		} else if (statusCode == 503) {
			return "ERROR 503: Service Unavailable --> (API Overloaded)";
		}
		return "ERROR";
	}

}
