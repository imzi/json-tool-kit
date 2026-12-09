package com.json.toolkit.app.service;

import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;

@Service
public class JsonProcessorService {
    private final ObjectMapper jsonMapper;

    private static final String JSON_ERROR_FORMAT =
            "Status: Failed, " +
                    "Error type: %s, " +
                    "Message: %s, " +
                    "Location: Line %d, Column %d";

    public JsonProcessorService(ObjectMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String process(List<String> filePaths) {

        if (filePaths == null || filePaths.isEmpty()) {
            return String.format(
                    JSON_ERROR_FORMAT,
                    "NO_EXISTING_JSON_ERROR",
                    "Please provide --jsonFile=<path>",
                    0,
                    0
            );
        }

        String jsonFilePath = filePaths.get(0);
        if (jsonFilePath.isBlank()) {
            return String.format(
                    JSON_ERROR_FORMAT,
                    "EMPTY_FILE_PATH_ERROR",
                    "JSON file path cannot be empty",
                    0,
                    0
            );
        }

        File jsonFile = new File(jsonFilePath);
        if (!jsonFile.isFile() || !jsonFile.exists()) {
            return String.format(
                    JSON_ERROR_FORMAT,
                    "FILE_DOES_NOT_EXIST_ERROR",
                    "File does not exist: " + jsonFilePath,
                    0,
                    0
            );
        }

        try {
            JsonNode jsonNode = jsonMapper.readTree(jsonFile);
            if (jsonNode == null || jsonNode.isEmpty()) {
                return String.format(
                        JSON_ERROR_FORMAT,
                        "EMPTY_JSON_ERROR",
                        "Invalid JSON: File is empty",
                        0,
                        0
                );
            }
            return jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(jsonNode);
        } catch (JacksonException e) {
            TokenStreamLocation location = e.getLocation();
            int line = 0;
            int column = 0;
            if (location != null) {
                line = location.getLineNr();
                column = location.getColumnNr();
            }

            return String.format(
                    JSON_ERROR_FORMAT,
                    "INVALID_JSON_ERROR",
                    "JSON processing error: " + e.getOriginalMessage(),
                    line,
                    column
            );
        }
    }
}
