package io.luzonni.quarkussocial.rest.resources;

import io.luzonni.quarkussocial.domain.model.Post;
import io.luzonni.quarkussocial.domain.model.User;
import io.luzonni.quarkussocial.repository.FollowerRepository;
import io.luzonni.quarkussocial.repository.PostRepository;
import io.luzonni.quarkussocial.repository.UserRepository;
import io.luzonni.quarkussocial.rest.dto.CreatePostRequest;
import io.luzonni.quarkussocial.rest.dto.PostResponse;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/users/{userId}/posts")
public class PostResource {

    private final UserRepository userRepository;
    private final PostRepository repository;
    private final FollowerRepository followerRepository;

    public PostResource(
            UserRepository userRepository,
            PostRepository postRepository,
            FollowerRepository followerRepository
    ) {
        this.userRepository = userRepository;
        this.repository = postRepository;
        this.followerRepository = followerRepository;
    }

    @POST
    @Transactional
    public Response savePost(
        @PathParam("userId")
        Long id,
        CreatePostRequest createPostRequest
    ) {
        User user = this.userRepository.findById(id);
        if(user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Post post = new Post();
        post.setContent(createPostRequest.getText());
        post.setUser(user);
        repository.persist(post);
        return Response
                .status(Response.Status.CREATED)
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listPosts(
        @PathParam("userId")
        Long id,
        @HeaderParam("followerId")
        Long followerId
    ) {
        User user = this.userRepository.findById(id);
        if(user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (followerId == null) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity("You forgot the header followId")
                    .build();
        }
        User follower = userRepository.findById(followerId);
        if(follower == null) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity("Follower not exists")
                    .build();
        }
        boolean follows = followerRepository.follows(follower, user);
        if(!follows) {
            return Response
                    .status(Response.Status.FORBIDDEN)
                    .entity("You are not following")
                    .build();
        }
        PanacheQuery<Post> query = repository.find(
                "user",
                Sort.by("dateTime", Sort.Direction.Descending),
                user
        );
        List<PostResponse> list = query.list().stream().map(PostResponse::from).toList();
        return Response
                .ok(list)
                .build();
    }

}
