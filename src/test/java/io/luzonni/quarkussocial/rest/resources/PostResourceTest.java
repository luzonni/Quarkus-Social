package io.luzonni.quarkussocial.rest.resources;

import io.luzonni.quarkussocial.domain.model.Follower;
import io.luzonni.quarkussocial.domain.model.Post;
import io.luzonni.quarkussocial.domain.model.User;
import io.luzonni.quarkussocial.repository.FollowerRepository;
import io.luzonni.quarkussocial.repository.PostRepository;
import io.luzonni.quarkussocial.repository.UserRepository;
import io.luzonni.quarkussocial.rest.dto.CreatePostRequest;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;

@QuarkusTest
@TestHTTPEndpoint(PostResource.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PostResourceTest {

    @Inject
    UserRepository userRepository;
    @Inject
    FollowerRepository followerRepository;
    @Inject
    PostRepository postRepository;
    Long userId;
    Long userNotFollowerId;
    Long userFollowerId;

    @BeforeEach
    @Transactional
    public void setUP() {
        //Usuario Padrão
        var user = new User();
        user.setAge(22);
        user.setName("Lucas Zonzini Lisboa");
        userRepository.persist(user);
        userId = user.getId();

        //Usuario que não segue ninguem.
        var userNotFollower = new User();
        userNotFollower.setAge(15);
        userNotFollower.setName("João Bobo");
        userRepository.persist(userNotFollower);
        userNotFollowerId = userNotFollower.getId();

        //Usuario seguido
        var userFollower = new User();
        userFollower.setAge(19);
        userFollower.setName("Paulo Eduardo");
        userRepository.persist(userFollower);
        userFollowerId = userFollower.getId();

        //Seguindo usuario padrão
        Follower follower = new Follower();
        follower.setUser(user);
        follower.setFollower(userFollower);
        followerRepository.persist(follower);

        //Criando post para usuario
        Post post = new Post();
        post.setUser(user);
        post.setContent("Hello World");
        postRepository.persist(post);

    }

    @Test
    @Order(1)
    @DisplayName("Should create a post for a user")
    public void createPostTest() {
        var postRequest = new CreatePostRequest();
        postRequest.setText("Some text");

        given()
                .contentType(ContentType.JSON)
                .body(postRequest)
                .pathParams("userId", userId)
            .when()
                .post() // A URL já está subentendida
            .then()
                .statusCode(201);
    }

    @Test
    @Order(2)
    @DisplayName("Should return 404 when trying to make a post for an inexistent user")
    public void userNotFoundTest() {
        var postRequest = new CreatePostRequest();
        postRequest.setText("Some text");

        var userId = 999;

        given()
                .contentType(ContentType.JSON)
                .body(postRequest)
                .pathParams("userId", userId)
                .when()
                .post() // A URL já está subentendida
                .then()
                .statusCode(404);
    }

    @Test
    @Order(3)
    @DisplayName("Should return 404 when user doesn't exist")
    public void listPostUserNotFoundTest() {
        var inexistentUserId = 999;
        given()
                .pathParams("userId", inexistentUserId)
                .when()
                .get()
                .then()
                .statusCode(404);
    }

    @Test
    @Order(4)
    @DisplayName("Should return 400 when followrId Header is not present")
    public void listPostFollowerHeaderNotSendTest() {
        given()
                .pathParams("userId", userId)
                .when()
                .get()
                .then()
                .statusCode(400)
                .body(Matchers.is("You forgot the header followId"));
    }

    @Test
    @Order(5)
    @DisplayName("Should return 400 when follower doesn't exist")
    public void listPostFollowerNotFoundTest() {

        var inexistentFollowerId = 999;

        given()
                .pathParams("userId", userId)
                .header("followerId", inexistentFollowerId)
                .when()
                .get()
                .then()
                .statusCode(400)
                .body(Matchers.is("Follower not exists"));
    }

    @Test
    @Order(6)
    @DisplayName("Should return 403 when follower isn't a follower")
    public void listPostNotAFollowerTest() {
        given()
                .pathParams("userId", userId)
                .header("followerId", userNotFollowerId)
                .when()
                .get()
                .then()
                .statusCode(403)
                .body(Matchers.is("You are not following"));
    }

    @Test
    @Order(7)
    @DisplayName("Should return posts")
    public void listPostTest() {
        given()
                .pathParams("userId", userId)
                .header("followerId", userFollowerId)
                .when()
                .get()
                .then()
                .statusCode(200)
                .body("size()", Matchers.is(1));
    }



}