package org.zemo.omninetchat.repository;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DemoUserRegistry {

    private final Map<String, String> users = new ConcurrentHashMap<>();

    public DemoUserRegistry() {
        users.put("u1", "Alice");
        users.put("u2", "Bob");
        users.put("u3", "Charlie");
    }

    public String getUsername(String id) {
        return users.get(id);
    }

    public boolean exists(String id) {
        return users.containsKey(id);
    }

    public Set<String> getAllUserIds() {
        return users.keySet();
    }
}

