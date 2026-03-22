package io.luzonni.quarkussocial.repository;

import io.luzonni.quarkussocial.domain.model.Follower;
import io.luzonni.quarkussocial.domain.model.User;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class FollowerRepository implements PanacheRepository<Follower> {

    public boolean follows(User follower, User followed) {
        Map<String,Object> params = new HashMap<>();
        params.put("follower", follower);
        params.put("followed", followed);

        PanacheQuery<Follower> query = find("follower =:follower and user =:followed", params);
        Optional<Follower> result = query.firstResultOptional();
        return result.isPresent();
    }

    public List<Follower> findByUser(Long userId) {
        PanacheQuery<Follower> query = find("user.id", userId);
        return query.list();
    }

    public void deleteByFollowerAndUser(Long followerId, Long userId) {
        Map<String,Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("followerId", followerId);
        delete("follower.id =:followerId and user.id =:userId", params);
    }
}
