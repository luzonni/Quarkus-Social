package io.luzonni.quarkussocial.rest.dto;

import io.luzonni.quarkussocial.domain.model.Post;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostResponse {

    private String content;
    private LocalDateTime dateTime;

    public static PostResponse from(Post post) {
        PostResponse response = new PostResponse();
        response.setContent(post.getContent());
        response.setDateTime(post.getDateTime());
        return response;
    }

}
