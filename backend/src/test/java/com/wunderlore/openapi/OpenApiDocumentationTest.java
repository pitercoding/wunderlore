package com.wunderlore.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

// The OpenAPI document is generated from the controllers, so a new endpoint appears in it on its
// own, but its summary, tag and error responses are written by hand. This test fails when an
// endpoint is added without them, so the documentation cannot quietly fall behind the API.
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    // These endpoints cannot fail in a way a client has to handle, so they document no error.
    private static final Set<String> WITHOUT_ERRORS = Set.of(
            "/health",
            "/api/games/which-character/questions");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldServeTheDocumentWithItsGeneralDescription() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Wunderlore API"))
                .andExpect(jsonPath("$.info.license.name").value("MIT"));
    }

    @Test
    void shouldServeSwaggerUi() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    void shouldDocumentEveryEndpointWithASummaryATagAndItsErrors() throws Exception {
        String document = mockMvc.perform(get("/v3/api-docs"))
                .andReturn().getResponse().getContentAsString();
        Map<String, Map<String, Map<String, Object>>> paths = JsonPath.read(document, "$.paths");
        List<String> declaredTags = JsonPath.read(document, "$.tags[*].name");

        assertThat(paths).isNotEmpty();

        paths.forEach((path, operations) -> operations.forEach((method, operation) -> {
            String endpoint = method.toUpperCase() + " " + path;

            assertThat((String) operation.get("summary")).as("summary of %s", endpoint).isNotBlank();
            assertThat(castList(operation.get("tags"))).as("tags of %s", endpoint)
                    .hasSize(1).isSubsetOf(declaredTags);

            Map<String, Object> responses = castMap(operation.get("responses"));
            Set<String> codes = responses.keySet();

            assertThat(codes).as("success response of %s", endpoint)
                    .anyMatch(code -> code.startsWith("2"));

            // Declaring an error response must not drop the schema of the success response.
            responses.entrySet().stream()
                    .filter(response -> response.getKey().startsWith("2"))
                    .forEach(response -> assertThat(castMap(response.getValue()))
                            .as("body schema of the %s response of %s", response.getKey(), endpoint)
                            .containsKey("content"));

            if (!WITHOUT_ERRORS.contains(path)) {
                assertThat(codes).as("error responses of %s", endpoint)
                        .anyMatch(code -> code.startsWith("4") || code.startsWith("5"));
            }
        }));
    }

    @SuppressWarnings("unchecked")
    private static List<String> castList(Object value) {
        return (List<String>) value;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Object value) {
        return (Map<String, Object>) value;
    }
}
