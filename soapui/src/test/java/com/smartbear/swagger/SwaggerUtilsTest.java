package com.smartbear.swagger;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertTrue;

public class SwaggerUtilsTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void createsSwagger2ImporterForSwagger2Json() throws Exception {
        assertTrue(SwaggerUtils.createSwaggerImporter(
                url("api.json", "{\"swagger\": \"2.0\", \"info\": {\"title\": \"t\", \"version\": \"1\"}, \"paths\": {}}"),
                null) instanceof Swagger2Importer);
    }

    @Test
    public void createsSwagger2ImporterForSwagger2Yaml() throws Exception {
        assertTrue(SwaggerUtils.createSwaggerImporter(
                url("api.yaml", "swagger: \"2.0\"\ninfo:\n  title: t\n  version: \"1\"\npaths: {}\n"),
                null) instanceof Swagger2Importer);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void rejectsOpenApi3Json() throws Exception {
        SwaggerUtils.createSwaggerImporter(
                url("api.json", "{\"openapi\": \"3.0.1\", \"info\": {\"title\": \"t\", \"version\": \"1\"}, \"paths\": {}}"),
                null);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void rejectsOpenApi3Yaml() throws Exception {
        SwaggerUtils.createSwaggerImporter(
                url("api.yaml", "openapi: 3.0.1\ninfo:\n  title: t\n  version: \"1\"\npaths: {}\n"),
                null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnsupportedJson() throws Exception {
        SwaggerUtils.createSwaggerImporter(url("api.json", "{\"swaggerVersion\": \"1.2\", \"apis\": []}"), null);
    }

    private String url(String name, String content) throws Exception {
        File file = folder.newFile(name);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return file.toURI().toURL().toString();
    }
}
