package org.zemo.omninetchat.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.zemo.omninetchat.repository.DemoUserRegistry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class OnlineUserTracker {

    private final Map<String, String> onlineUsers = new ConcurrentHashMap<>();

    @Autowired
    private DemoUserRegistry demoUserRegistry;

    public String getSessionId(String userId) {
        return onlineUsers.get(userId);
    }

    @EventListener
    public void onConnect(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String userId = accessor.getFirstNativeHeader("userId");

        if (userId == null || !demoUserRegistry.exists(userId)) {
            throw new RuntimeException("Invalid or missing userId");
        }

        onlineUsers.put(userId, accessor.getSessionId());
        System.out.println(demoUserRegistry.getUsername(userId) + " connected.");
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        onlineUsers.values().remove(event.getSessionId());
    }

    public boolean isOnline(String userId) {
        return onlineUsers.containsKey(userId);
    }
}
