package org.example.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class JsonDataReader {
    public static String readJson(String fileName) {

        try (InputStream inputStream =
                     JsonDataReader.class.getClassLoader()
                             .getResourceAsStream("testdata/" + fileName)) {

            if (inputStream == null) {
                throw new IllegalArgumentException(
                        "File not found: " + fileName);
            }

            return new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to read JSON file: " + fileName, e);
        }
    }
}
