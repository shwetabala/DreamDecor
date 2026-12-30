# DreamDecor

DreamDecor is a JavaFX interior design app. You describe a room, an AI model suggests furniture with sizes, and you arrange the pieces in a scale model of the room. The app then searches online for matching products.

## Features

- **AI chat:** asks for the room's dimensions and type, then suggests up to eight pieces of furniture with sizes.
- **Model room:** shows each chosen piece to scale.
- **Product search:** finds online listings that match your preferences, such as "I want the sofa to be pink".
- **Export:** saves the furniture list and product links to `DreamDecor.txt` in your Downloads folder.

## Controls

| Key | Action |
| --- | --- |
| Arrow keys | Move the selected piece |
| R | Rotate the selected piece by 10 degrees |

## How It Works

1. `ChatPanel` collects the room details and passes them to `InteriorAI`.
2. `InteriorAI` sends a prompt to GPT-OSS 120B through the Groq API and extracts the message from the JSON response.
3. The chosen pieces become `Furniture` objects, which `RoomPanel` draws to scale and `ListPanel` lists.
4. `InteriorAI` finds products with the Brave Search API.
5. `Download` writes the final list to a text file.

## Running the App

You need JDK 17 or later, Maven, and your own API keys for [Groq](https://console.groq.com) and [Brave Search](https://brave.com/search/api/).

1. Clone this repository.
2. In `src/main/java/com/example/InteriorAI.java`, replace `YOUR_GROQ_API_KEY_HERE` and `YOUR_BRAVE_API_KEY_HERE` with your keys. Do not commit them.
3. Run `mvn javafx:run`, or open the project in VS Code and run `DreamDecor.java`.

## Built With

Java 17, JavaFX 21, Maven, json-simple, Groq API, Brave Search API

## Team

This was a three-person final project for AP Computer Science A. I wrote the AI classes: the prompts, API requests, JSON parsing, product search, and error handling. My teammates wrote the interface, including scaling and movement, and the furniture and download classes.
