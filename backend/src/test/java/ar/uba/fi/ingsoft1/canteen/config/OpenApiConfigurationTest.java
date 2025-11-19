package ar.uba.fi.ingsoft1.canteen.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OpenApiCustomizer;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiConfigurationTest {

    private OpenApiConfiguration openApiConfiguration;
    private OpenApiCustomizer customizer;

    @BeforeEach
    void setUp() {
        openApiConfiguration = new OpenApiConfiguration();
        customizer = openApiConfiguration.customerGlobalHeaderOpenApiCustomizer();
    }

    @Test
    void customerGlobalHeaderOpenApiCustomizer_shouldReturnNonNullCustomizer() {
        assertNotNull(customizer);
    }

    @Test
    void customizer_shouldAddSecurityToNonPublicEndpoints() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        PathItem pathItem = new PathItem();
        Operation operation = new Operation();
        operation.addTagsItem("products");
        operation.setResponses(new ApiResponses());
        pathItem.get(operation);

        paths.addPathItem("/api/products", pathItem);
        openAPI.setPaths(paths);

        customizer.customise(openAPI);

        List<SecurityRequirement> securityRequirements = operation.getSecurity();
        assertNotNull(securityRequirements);
        assertFalse(securityRequirements.isEmpty());
        assertTrue(securityRequirements.get(0).containsKey(OpenApiConfiguration.BEARER_AUTH_SCHEME_KEY));
    }

    @Test
    void customizer_shouldRemove403FromPublicEndpoints() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        PathItem pathItem = new PathItem();
        Operation operation = new Operation();
        operation.addTagsItem("auth");
        ApiResponses responses = new ApiResponses();
        responses.addApiResponse("403", null);
        responses.addApiResponse("200", null);
        operation.setResponses(responses);
        pathItem.post(operation);

        paths.addPathItem("/users", pathItem); // Public endpoint
        openAPI.setPaths(paths);

        customizer.customise(openAPI);

        assertFalse(operation.getResponses().containsKey("403"));
        assertTrue(operation.getResponses().containsKey("200"));
    }

    @Test
    void customizer_shouldNotAddSecurityToPublicEndpoints() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        PathItem pathItem = new PathItem();
        Operation operation = new Operation();
        operation.addTagsItem("auth");
        operation.setResponses(new ApiResponses());
        pathItem.post(operation);

        paths.addPathItem("/sessions", pathItem); // Public endpoint
        openAPI.setPaths(paths);

        customizer.customise(openAPI);

        List<SecurityRequirement> securityRequirements = operation.getSecurity();
        assertTrue(securityRequirements == null || securityRequirements.isEmpty() ||
                !securityRequirements.get(0).containsKey(OpenApiConfiguration.BEARER_AUTH_SCHEME_KEY));
    }

    @Test
    void customizer_shouldCollectAndSortTags() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        PathItem pathItem1 = new PathItem();
        Operation operation1 = new Operation();
        operation1.addTagsItem("users");
        operation1.setResponses(new ApiResponses());
        pathItem1.get(operation1);

        PathItem pathItem2 = new PathItem();
        Operation operation2 = new Operation();
        operation2.addTagsItem("products");
        operation2.setResponses(new ApiResponses());
        pathItem2.get(operation2);

        PathItem pathItem3 = new PathItem();
        Operation operation3 = new Operation();
        operation3.addTagsItem("combos");
        operation3.setResponses(new ApiResponses());
        pathItem3.get(operation3);

        paths.addPathItem("/api/users", pathItem1);
        paths.addPathItem("/api/products", pathItem2);
        paths.addPathItem("/api/combos", pathItem3);
        openAPI.setPaths(paths);

        customizer.customise(openAPI);

        assertNotNull(openAPI.getTags());
        assertEquals(3, openAPI.getTags().size());
        // Tags should be sorted alphabetically
        assertEquals("combos", openAPI.getTags().get(0).getName());
        assertEquals("products", openAPI.getTags().get(1).getName());
        assertEquals("users", openAPI.getTags().get(2).getName());
    }

    @Test
    void customizer_shouldHandleMultipleOperationsPerPath() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        PathItem pathItem = new PathItem();
        Operation getOp = new Operation();
        getOp.addTagsItem("products");
        getOp.setResponses(new ApiResponses());
        pathItem.get(getOp);

        Operation postOp = new Operation();
        postOp.addTagsItem("products");
        postOp.setResponses(new ApiResponses());
        pathItem.post(postOp);

        paths.addPathItem("/api/products", pathItem);
        openAPI.setPaths(paths);

        customizer.customise(openAPI);

        assertNotNull(getOp.getSecurity());
        assertFalse(getOp.getSecurity().isEmpty());
        assertNotNull(postOp.getSecurity());
        assertFalse(postOp.getSecurity().isEmpty());
    }

    @Test
    void customizer_shouldHandleEmptyPaths() {
        OpenAPI openAPI = new OpenAPI();
        openAPI.setPaths(new Paths());

        assertDoesNotThrow(() -> customizer.customise(openAPI));
        assertNotNull(openAPI.getTags());
        assertTrue(openAPI.getTags().isEmpty());
    }

    @Test
    void bearerAuthSchemeKey_shouldHaveCorrectValue() {
        assertEquals("Bearer Authentication", OpenApiConfiguration.BEARER_AUTH_SCHEME_KEY);
    }

    @Test
    void customizer_shouldHandleDuplicateTags() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        PathItem pathItem1 = new PathItem();
        Operation operation1 = new Operation();
        operation1.addTagsItem("products");
        operation1.setResponses(new ApiResponses());
        pathItem1.get(operation1);

        PathItem pathItem2 = new PathItem();
        Operation operation2 = new Operation();
        operation2.addTagsItem("products");
        operation2.setResponses(new ApiResponses());
        pathItem2.post(operation2);

        paths.addPathItem("/api/products", pathItem1);
        paths.addPathItem("/api/products/{id}", pathItem2);
        openAPI.setPaths(paths);

        customizer.customise(openAPI);

        assertNotNull(openAPI.getTags());
        assertEquals(1, openAPI.getTags().size());
        assertEquals("products", openAPI.getTags().get(0).getName());
    }
}
