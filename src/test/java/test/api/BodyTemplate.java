package test.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class BodyTemplate {

    private static final String BASE_PATH = "src/test/resources/requestBodies/";

    public static String load(String templateName) {
        String path = BASE_PATH + templateName + ".json";
        try {
            return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Cannot load request body template: " + path, e);
        }
    }
}
