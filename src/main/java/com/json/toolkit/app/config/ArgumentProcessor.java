package com.json.toolkit.app.config;

import com.fasterxml.jackson.core.JsonLocation;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;

@Component
public class ArgumentProcessor implements ApplicationRunner {
    private final ObjectMapper jsonMapper;

    private static final String JSON_ERROR_FORMAT =
                    "Status: Failed, " +
                    "Error type: %s, " +
                    "Message: %s, " +
                    "Location: Line %d, Column %d";

    public ArgumentProcessor(ObjectMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> filePaths = args.getOptionValues("jsonFile");

        if (filePaths == null || filePaths.isEmpty()) {
            String message = String.format(
                    JSON_ERROR_FORMAT,
                    "NO_EXISTING_JSON_ERROR",
                    "Please provide --jsonFile=<path>",
                    0,
                    0
            );
            System.out.println(message);
            return;
        }
        String jsonFilePath =  filePaths.get(0);
        if (jsonFilePath.isBlank()) {
            String message = String.format(
                    JSON_ERROR_FORMAT,
                    "EMPTY_FILE_PATH_ERROR",
                    "JSON file path cannot be empty",
                    0,
                    0
            );
            System.out.println(message);
            return;
        }

        File jsonFile = new File(jsonFilePath);
        if (!jsonFile.isFile() || !jsonFile.exists()){
            String message = String.format(
                    JSON_ERROR_FORMAT,
                    "FILE_DOES_NOT_EXIST_ERROR",
                    "File does not exist: " + jsonFilePath,
                    0,
                    0
            );
            System.out.println(message);
            return;
        }

        try {
            JsonNode jsonNode = jsonMapper.readTree(jsonFile);
            if (jsonNode == null || jsonNode.isEmpty()) {
                String message = String.format(
                        JSON_ERROR_FORMAT,
                        "EMPTY_JSON_ERROR",
                        "Invalid JSON: File is empty",
                        0,
                        0
                );
                System.out.println(message);
                return;
            }
            String prettyJson = jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(jsonNode);
            System.out.println("Loaded a valid JSON file: "+prettyJson);
        } catch (JacksonException e) {
            TokenStreamLocation location = e.getLocation();
            int line = 0;
            int column = 0;
            if (location != null) {
                line = location.getLineNr();
                column = location.getColumnNr();
            }

            String message = String.format(
                    JSON_ERROR_FORMAT,
                    "INVALID_JSON_ERROR",
                    "JSON processing error: " + e.getOriginalMessage(),
                    line,
                    column
            );
            System.out.println(message);
        }
    }
}
