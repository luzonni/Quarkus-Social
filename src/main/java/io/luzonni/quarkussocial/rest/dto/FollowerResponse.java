package io.luzonni.quarkussocial.rest.dto;

import io.luzonni.quarkussocial.domain.model.Follower;
import lombok.Data;

@Data
public class FollowerResponse {

    private Long id;
    private Long followerId;
    private String name;

    public FollowerResponse() {}

    public FollowerResponse(Follower follower) {
        this(follower.getId(), follower.getFollower().getId(), follower.getFollower().getName());
    }

    public FollowerResponse(Long id, Long followerId, String name) {
        this.id = id;
        this.followerId = followerId;
        this.name = name;
    }

}
