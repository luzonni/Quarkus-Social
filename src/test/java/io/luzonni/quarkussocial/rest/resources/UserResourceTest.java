package io.luzonni.quarkussocial.rest.resources;

import io.luzonni.quarkussocial.rest.dto.CreateUserRequest;
import io.luzonni.quarkussocial.rest.dto.ResponseError;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;

import java.net.URL;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserResourceTest {

    @TestHTTPResource("/users")
    URL apiURL;

    @Test
    @Order(1)
    @DisplayName("Should create an user successfully")
    public void CreateUserTest() {
        var user = new CreateUserRequest();
        user.setName("Luzonni Quarkus");
        user.setAge(22);

        Response response =
            given()
                .contentType(ContentType.JSON)
                .body(user)
            .when()
                .post(apiURL)
            .then()
                .extract().response();

        assertEquals(201, response.statusCode());
        assertNotNull(response.jsonPath().getString("id"));
    }

    @Test
    @Order(2)
    @DisplayName("Should return error when json is not valid")
    public void CreateUserValidationErrorTest() {
        var user = new CreateUserRequest();
        user.setName(null);
        user.setAge(null);

        var response =
            given()
                .contentType(ContentType.JSON)
                .body(user)
            .when()
                .post(apiURL)
            .then()
                .extract().response();

        assertEquals(ResponseError.UNPROCESSABLE_ENTITY_STATUS, response.statusCode());
        assertEquals("Validation error", response.jsonPath().getString("message"));

        List<Map<String, Object>> errors = response.jsonPath().getList("errors");
        assertNotNull(errors.getFirst().get("message"));
        //assertEquals("Name is required", errors.getFirst().get("message"));
        assertNotNull(errors.get(1).get("message"));
        //assertEquals("Age is required", errors.get(1).get("message"));
    }

    @Test
    @Order(3)
    @DisplayName("Should list all users")
    public void ListAllUserTest() {
        var response =
                given()
                        .when().get(apiURL)
                        .then()
                        .statusCode(200)
                        .body("size()", Matchers.is(1));
    }

}