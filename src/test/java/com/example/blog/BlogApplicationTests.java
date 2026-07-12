package com.example.blog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BlogApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String adminToken;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    @BeforeEach
    void setUp() {
        // Login once before each test to get a fresh token
        Map<String, String> loginBody = new LinkedHashMap<>();
        loginBody.put("username", "admin");
        loginBody.put("password", "admin123");

        ResponseEntity<Map> loginResp = restTemplate.postForEntity(
                baseUrl() + "/api/auth/login", loginBody, Map.class);

        if (loginResp.getBody() != null && loginResp.getBody().containsKey("data")) {
            Map<String, Object> data = (Map<String, Object>) loginResp.getBody().get("data");
            if (data != null) {
                adminToken = (String) data.get("token");
            }
        }
        // Use a hardcoded retry if needed
        if (adminToken == null) {
            ResponseEntity<Map> retry = restTemplate.postForEntity(
                    baseUrl() + "/api/auth/login", loginBody, Map.class);
            if (retry.getBody() != null && retry.getBody().containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) retry.getBody().get("data");
                if (data != null) adminToken = (String) data.get("token");
            }
        }
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (adminToken != null) {
            headers.setBearerAuth(adminToken);
        }
        return headers;
    }

    // ===================== Auth Tests =====================

    @Test
    @Order(1)
    void login_Success() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("username", "admin");
        body.put("password", "admin123");

        ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl() + "/api/auth/login", body, Map.class);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().get("code"));

        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
        assertNotNull(data);
        assertNotNull(data.get("token"));
    }

    @Test
    @Order(2)
    void login_WrongPassword() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("username", "admin");
        body.put("password", "wrongpassword");

        ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl() + "/api/auth/login", body, Map.class);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(401, response.getBody().get("code"));
    }

    // ===================== Category Tests =====================

    @Test
    @Order(10)
    void createCategory_Success() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("name", "TestCategory");
        body.put("description", "A test category");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, authHeaders());
        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/categories", HttpMethod.POST, request, Map.class);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
        assertNotNull(data);
        assertEquals("TestCategory", data.get("name"));
    }

    @Test
    @Order(11)
    void listCategories_Success() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/categories", Map.class);

        assertEquals(200, response.getStatusCodeValue());
        List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
        assertNotNull(data);
        assertTrue(data.size() >= 1);
    }

    @Test
    @Order(12)
    void deleteCategory_WithoutAuth() {
        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/categories/1", HttpMethod.DELETE, null, Map.class);

        // Should be 403 Forbidden or 401 Unauthorized
        assertTrue(response.getStatusCodeValue() == 401 || response.getStatusCodeValue() == 403);
    }

    // ===================== Tag Tests =====================

    @Test
    @Order(20)
    void createTag_Success() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("name", "TestTag");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, authHeaders());
        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/tags", HttpMethod.POST, request, Map.class);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
        assertNotNull(data);
        assertEquals("TestTag", data.get("name"));
    }

    @Test
    @Order(21)
    void listTags_Success() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/tags", Map.class);

        assertEquals(200, response.getStatusCodeValue());
        List<Map<String, Object>> data = (List<Map<String, Object>>) response.getBody().get("data");
        assertNotNull(data);
        assertTrue(data.size() >= 1);
    }

    // ===================== Article Tests =====================

    @Test
    @Order(30)
    void createArticle_Success() {
        // Create a category and capture its ID
        Map<String, String> catBody = new LinkedHashMap<>();
        catBody.put("name", "Tech");
        HttpEntity<Map<String, String>> catReq = new HttpEntity<>(catBody, authHeaders());
        ResponseEntity<Map> catResp = restTemplate.exchange(
                baseUrl() + "/api/categories", HttpMethod.POST, catReq, Map.class);
        Map<String, Object> catData = (Map<String, Object>) catResp.getBody().get("data");
        Integer categoryId = (Integer) catData.get("id");

        Map<String, String> tagBody = new LinkedHashMap<>();
        tagBody.put("name", "Java");
        HttpEntity<Map<String, String>> tagReq = new HttpEntity<>(tagBody, authHeaders());
        ResponseEntity<Map> tagResp = restTemplate.exchange(
                baseUrl() + "/api/tags", HttpMethod.POST, tagReq, Map.class);
        Map<String, Object> tagData = (Map<String, Object>) tagResp.getBody().get("data");
        Integer tagId = (Integer) tagData.get("id");

        // Create article using the created category and tag IDs
        Map<String, Object> articleBody = new LinkedHashMap<>();
        articleBody.put("title", "Integration Test Article");
        articleBody.put("content", "Content for testing");
        articleBody.put("summary", "Test summary");
        articleBody.put("categoryId", categoryId);
        articleBody.put("status", "PUBLISHED");
        articleBody.put("tagIds", Collections.singletonList(tagId));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(articleBody, authHeaders());
        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl() + "/api/articles", HttpMethod.POST, request, Map.class);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
        assertNotNull(data);
        assertEquals("Integration Test Article", data.get("title"));
        assertEquals("Tech", data.get("categoryName"));
        assertNotNull(data.get("tags"));
    }

    @Test
    @Order(31)
    void listArticles_Success() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/articles?page=1&size=10", Map.class);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
        assertNotNull(data);
        assertTrue((Integer) data.get("total") >= 0);
    }

    @Test
    @Order(32)
    void getArticle_NotFound() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/articles/99999", Map.class);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(404, response.getBody().get("code"));
    }

    @Test
    @Order(33)
    void createArticle_WithoutAuth() {
        Map<String, Object> articleBody = new LinkedHashMap<>();
        articleBody.put("title", "Unauthorized Article");
        articleBody.put("content", "Should not be created");

        ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl() + "/api/articles", articleBody, Map.class);

        assertTrue(response.getStatusCodeValue() == 401 || response.getStatusCodeValue() == 403);
    }

    // ===================== Public Access Tests =====================

    @Test
    @Order(40)
    void publicAccess_Articles() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/articles", Map.class);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    @Order(41)
    void publicAccess_Categories() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/categories", Map.class);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    @Order(42)
    void publicAccess_Tags() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl() + "/api/tags", Map.class);
        assertEquals(200, response.getStatusCodeValue());
    }
}
