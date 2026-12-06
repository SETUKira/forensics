package Serializer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import model.*;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;




public class JsonSerializer {
    ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT) // init JSON serializer + pretty print
            .disable(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED);

    public String saveArrays (Path resultsDir,Bodies body, Content content) throws IOException // Serialize arraylist into JSON and put results into generated folder
    {
        if (body == null || content == null) {
            return "failed to save";
        }

        appendToJsonArray(resultsDir.resolve("body.json"),body);
        appendToJsonArray(resultsDir.resolve("content.json"),content);
            return "saved successfully";
    }
    private void appendToJsonArray(Path file, Object value) throws IOException {
        ArrayNode array;

        if (Files.exists(file) && Files.size(file) > 0) {
            JsonNode existing = mapper.readTree(file.toFile());

            if (!existing.isArray()) {
                throw new IOException("expected: " + file);
            }

            array = (ArrayNode) existing;
        } else {
            array = mapper.createArrayNode();
        }

        array.add(mapper.valueToTree(value));

        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), array);
    }

    public List<JsonObject> readJSONtoArray(Path resultsDir, String value)
            throws IOException {

        Path bodyJsonPath = resultsDir.resolve("body.json");
        Path contentJsonPath = resultsDir.resolve("content.json");

        JsonArray bodies;
        JsonArray fileContents;

        try (Reader reader = Files.newBufferedReader(bodyJsonPath)) {
            bodies = JsonParser.parseReader(reader).getAsJsonArray();
        }

        try (Reader reader = Files.newBufferedReader(contentJsonPath)) {
            fileContents = JsonParser.parseReader(reader).getAsJsonArray();
        }

        List<JsonObject> results = new ArrayList<>();

        for (JsonElement contentElement : fileContents) {
            JsonObject content = contentElement.getAsJsonObject();
            String contentText = content.get("extractedTxt").getAsString();

            if (!contentText.contains(value)) {
                continue;
            }

            String id = content.get("id").getAsString();

            for (JsonElement bodyElement : bodies) {
                JsonObject file = bodyElement.getAsJsonObject();

                if (file.get("id").getAsString().equals(id)) {
                    JsonObject result = new JsonObject();
                    result.add("text", content);
                    result.add("file", file);
                    results.add(result);
                }
            }
        }

        return results;
    }
}
