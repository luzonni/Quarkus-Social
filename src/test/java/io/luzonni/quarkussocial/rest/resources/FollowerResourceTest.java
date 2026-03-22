package io.luzonni.quarkussocial.rest.resources;

import io.luzonni.quarkussocial.domain.model.Follower;
import io.luzonni.quarkussocial.domain.model.User;
import io.luzonni.quarkussocial.repository.FollowerRepository;
import io.luzonni.quarkussocial.repository.UserRepository;
import io.luzonni.quarkussocial.rest.dto.FollowerRequest;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@TestHTTPEndpoint(FollowerResource.class)
class FollowerResourceTest {

    @Inject
    UserRepository userRepository;
    Long userId;
    Long followerId;

    @Inject
    FollowerRepository followerRepository;


    @BeforeEach
    @Transactional
    void setUp() {
        //Usuario Padrão
        var user = new User();
        user.setAge(22);
        user.setName("Lucas Zonzini Lisboa");
        userRepository.persist(user);
        userId = user.getId();

        //Usuario Seguidor
        var follower = new User();
        follower.setAge(19);
        follower.setName("Paulo Eduardo");
        userRepository.persist(follower);
        followerId = follower.getId();

        //Criando FollowerEntity
        var followerEntity = new Follower();
        followerEntity.setFollower(follower);
        followerEntity.setUser(user);
        followerRepository.persist(followerEntity);
    }

    @Test
    @DisplayName("Should return 409 when followerId is equal to UserId")
    public void sameUserAsFollowerTest() {

        var body = new FollowerRequest();
        body.setFollowerId(userId);

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .pathParams("userId", userId)
            .when()
                .put()
            .then()
                .statusCode(409)
                .body(Matchers.is("You can't follow yourself"));
    }

    @Test
    @DisplayName("Should return 404 on follow a user when userId doesn't exist")
    public void userNotFoundWhenTryingToFollowTest() {

        var body = new FollowerRequest();
        body.setFollowerId(userId);

        var inexistentUserId = 999;

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .pathParams("userId", inexistentUserId)
            .when()
                .put()
            .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should follow a user")
    public void followUserTest() {

        var body = new FollowerRequest();
        body.setFollowerId(followerId);

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .pathParams("userId", userId)
            .when()
                .put()
            .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("Should return 404 on list user followers and userId doesn't exist")
    public void userNotFoundWhenListingFollowersTest() {
        var inexistentUserId = 999;
        given()
                .contentType(ContentType.JSON)
                .pathParams("userId", inexistentUserId)
            .when()
                .get()
            .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should list a users followers")
    public void listFollowersTest() {
        var response = given()
                .contentType(ContentType.JSON)
                .pathParams("userId", userId)
            .when()
                .get()
            .then()
                .statusCode(200)
                .extract().response();
        int followersCount = response.jsonPath().getInt("count");
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatusCode());
        assertEquals(1, followersCount);
    }

    @Test
    @DisplayName("Should return 404 on unfollow user and userId doesn't exist")
    public void userNotFoundWhenUnfollowAnUserTest() {
        var inexistentUserId = 999;

        given()
                .pathParams("userId", inexistentUserId)
                .queryParam("followerId", followerId)
            .when()
                .delete()
            .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should unfollow an user")
    public void unfollowUserTest() {

        given()
                .pathParams("userId", userId)
                .queryParam("followerId", followerId)
            .when()
                .delete()
            .then()
                .statusCode(204);
    }

}