package io.luzonni.quarkussocial.rest.resources;

import io.luzonni.quarkussocial.domain.model.User;
import io.luzonni.quarkussocial.repository.UserRepository;
import io.luzonni.quarkussocial.rest.dto.CreateUserRequest;
import io.luzonni.quarkussocial.rest.dto.ResponseError;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Set;

@Path("/users")
public class UserResource {

    private final UserRepository repository;
    private final Validator validator;

    @Inject
    public UserResource(UserRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @POST
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createUser(
            CreateUserRequest userRequest
    ) {
        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(userRequest);
        if (!violations.isEmpty()) {
            return ResponseError.createError(violations).withStatusCode(ResponseError.UNPROCESSABLE_ENTITY_STATUS);
        }
        User user = new User();
        user.setAge(userRequest.getAge());
        user.setName(userRequest.getName());
        repository.persist(user);
        return Response
                .status(Response.Status.CREATED)
                .entity(user)
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listAllUsers() {
        PanacheQuery<User> all = repository.findAll();
        return Response.ok(all.list()).build();
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response deleteUser(
            @PathParam("id")
            Long id
    ) {
        User user = repository.findById(id);
        if(user != null) {
            repository.delete(user);
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @PUT
    @Transactional
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateUser(
            @PathParam("id")
            Long id,
            CreateUserRequest cur
    ) {
        User user = repository.findById(id);
        if(user != null) {
            if(cur.getName() != null)
                user.setName(cur.getName());
            if(cur.getAge() != null)
                user.setAge(cur.getAge());
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }


}
