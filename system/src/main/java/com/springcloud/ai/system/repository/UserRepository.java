package com.springcloud.ai.system.repository;

import com.springcloud.ai.system.entity.User;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserRepository {

    private final Map<String, User> userMap = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1);

    public UserRepository() {
        User admin = new User();
        admin.setId(idGenerator.getAndIncrement());
        admin.setUsername("admin");
        admin.setPassword("$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2");
        admin.setNickname("管理员");
        admin.setEmail("admin@example.com");
        admin.setPhone("13800138000");
        admin.setEnabled(true);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        userMap.put("admin", admin);
    }

    public User findByUsername(String username) {
        return userMap.get(username);
    }

    public boolean existsByUsername(String username) {
        return userMap.containsKey(username);
    }

    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idGenerator.getAndIncrement());
            user.setCreateTime(LocalDateTime.now());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMap.put(user.getUsername(), user);
        return user;
    }

}
