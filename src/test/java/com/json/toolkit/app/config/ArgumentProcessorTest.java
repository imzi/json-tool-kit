package com.json.toolkit.app.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationArguments;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import tools.jackson.databind.ObjectMapper;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArgumentProcessorTest {
    @TempDir
    Path tempDir;

    private ArgumentProcessor processor;

    @BeforeEach
    void initializeProcessor(){
        processor = new ArgumentProcessor(new ObjectMapper());
    }

    @Test
    void shouldLoadValidJsonFile() throws Exception {
        File file = tempDir.resolve("valid.json").toFile();
        java.nio.file.Files.writeString(
                file.toPath(),
                "{\"name\":\"John\",\"age\":25}"
        );
        String output = runProcessor(file.getAbsolutePath());

        assertTrue(output.contains("Loaded a valid JSON file"));
        assertTrue(output.contains("\"name\""));
        assertTrue(output.contains("\"John\""));
    }

    @Test
    void shouldHandleMissingArgument() throws Exception {
        ApplicationArguments args = mock(ApplicationArguments.class);
        when(args.getOptionValues("jsonFile")).thenReturn(null);

        String output = captureOutput(() -> processor.run(args));

        assertTrue(output.contains("Please provide --jsonFile"));
    }

    @Test
    void shouldHandleEmptyArgument() throws Exception {
        String output = runProcessor("");

        assertTrue(output.contains("JSON file path cannot be empty"));
    }

    @Test
    void shouldHandleNonExistingFile() throws Exception {
        File file = tempDir.resolve("missing.json").toFile();

        String output = runProcessor(file.getAbsolutePath());

        assertTrue(output.contains("File does not exist:"));
    }

    @Test
    void shouldHandleInvalidJson() throws Exception {
        File file = tempDir.resolve("invalid.json").toFile();

        java.nio.file.Files.writeString(
                file.toPath(),
                "{\"name\": }"
        );

        String output = runProcessor(file.getAbsolutePath());

        assertTrue(output.contains("JSON processing error"));
    }

    @Test
    void shouldHandleEmptyJsonFile() throws Exception {
        File file = tempDir.resolve("empty.json").toFile();

        java.nio.file.Files.writeString(file.toPath(), "");

        String output = runProcessor(file.getAbsolutePath());

        assertTrue(output.contains("Invalid JSON: File is empty"));
    }

    private String runProcessor(String filePath) throws Exception {
        ApplicationArguments args = mock(ApplicationArguments.class);

        when(args.getOptionValues("jsonFile"))
                .thenReturn(List.of(filePath));

        return captureOutput(() -> processor.run(args));
    }

    private String captureOutput(Runnable action) throws Exception {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }

}