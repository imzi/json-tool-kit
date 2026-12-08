package com.json.toolkit.app.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.File;

@Component
public class ArgumentProcessor implements ApplicationRunner {
    private final ObjectMapper jsonMapper;

    public ArgumentProcessor(ObjectMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        String jsonFilePath =  args.getOptionValues("jsonFile").get(0);
        if (jsonFilePath == null || jsonFilePath.isEmpty()){
            System.out.println("Please provide --jsonFile=<path>");
            return;
        }

        File jsonFile = new File(jsonFilePath);
        if (!jsonFile.isFile() || !jsonFile.exists()){
            System.out.println("File does not exist: " + jsonFilePath);
            return;
        }

        try {
            JsonNode jsonNode = jsonMapper.readTree(jsonFile);
            String prettyJson = jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(jsonNode);
            System.out.println("Loaded a valid JSON file: "+prettyJson);
        } catch (JacksonException e) {
            System.out.println("JSON processing error: " + e.getOriginalMessage());
        }
    }
}
