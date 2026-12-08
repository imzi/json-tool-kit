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
    @Override
    public void run(ApplicationArguments args) {
        String jsonFilePath =  args.getOptionValues("jsonFile").get(0);
        File jsonFile = new File(jsonFilePath);
        ObjectMapper jsonMapper = new ObjectMapper();

        try {
            JsonNode jsonNode = jsonMapper.readTree(jsonFile);
            String prettyJson = jsonMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(jsonNode);
            System.out.println("Loaded a valid JSON file: "+prettyJson);
        } catch (JacksonException e) {
            System.out.println("Invalid JSON: " + e.getMessage());

        }
    }
}
