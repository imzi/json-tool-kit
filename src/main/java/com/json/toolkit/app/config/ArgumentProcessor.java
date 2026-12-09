package com.json.toolkit.app.config;

import com.json.toolkit.app.service.JsonProcessorService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArgumentProcessor implements ApplicationRunner {
    private final JsonProcessorService jsonProcessorService;

    public ArgumentProcessor(JsonProcessorService jsonProcessorService) {
        this.jsonProcessorService = jsonProcessorService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        List<String> filePaths = args.getOptionValues("jsonFile");
        if (filePaths != null) {
            this.jsonProcessorService.process(filePaths);
        } else {
            throw new Exception("Please provide a JSON file to process");
        }
    }
}
