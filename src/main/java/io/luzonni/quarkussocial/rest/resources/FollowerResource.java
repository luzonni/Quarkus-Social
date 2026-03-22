package io.luzonni.quarkussocial.rest.resources;

import io.luzonni.quarkussocial.domain.model.Follower;
import io.luzonni.quarkussocial.domain.model.User;
import io.luzonni.quarkussocial.repository.FollowerRepository;
import io.luzonni.quarkussocial.repository.UserRepository;
import io.luzonni.quarkussocial.rest.dto.FollowerRequest;
import io.luzonni.quarkussocial.rest.dto.FollowerResponse;
import io.luzonni.quarkussocial.rest.dto.FollowersPerUserResponse;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("users/{userId}/followers")
public class FollowerResource {

    private final FollowerRepository repository;
    private final UserRepository userRepository;

    @Inject
    public FollowerResource(FollowerRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response followUser(
            @PathParam("userId")
            Long userId,
            FollowerRequest request
    ) {
        if(userId.equals(request.getFollowerId())) {
            return Response
                    .status(Response.Status.CONFLICT)
                    .entity("You can't follow yourself")
                    .build();
        }
        User user = userRepository.findById(userId);
        if(user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        User follower = userRepository.findById(request.getFollowerId());
        if(follower == null) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity("You can't follow an inexistent user!")
                    .build();
        }
        if(!repository.follows(follower, user)) {
            Follower entity = new Follower();
            entity.setUser(user);
            entity.setFollower(follower);
            repository.persist(entity);
        }
        return Response.status(Response.Status.NO_CONTENT).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listFollowers(
            @PathParam("userId")
            Long userId
    ) {
        User user = userRepository.findById(userId);
        if(user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        List<Follower> list = repository.findByUser(userId);
        FollowersPerUserResponse response = new FollowersPerUserResponse();
        response.setCount(list.size());
        List<FollowerResponse> followersList = list.stream().map(FollowerResponse::new).toList();
        response.setContent(followersList);
        return Response.ok(response).build();
    }

    @DELETE
    @Transactional
    public Response unfollowUser(
            @PathParam("userId")
            Long userId,
            @QueryParam("followerId")
            Long followerId
    ) {
        if(followerId == null) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity("followerId is required")
                    .build();
        }
        User user = userRepository.findById(userId);
        if(user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        repository.deleteByFollowerAndUser(followerId, userId);
        return Response.status(Response.Status.NO_CONTENT).build();
    }

}
