package org.zemo.omninetchat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import org.zemo.omninetchat.config.OnlineUserTracker;
import org.zemo.omninetchat.entities.ChatMessage;
import org.zemo.omninetchat.repository.ChatMessageRepository;
import org.zemo.omninetchat.repository.DemoUserRegistry;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private OnlineUserTracker onlineUserTracker;

    @Autowired
    private DemoUserRegistry demoUserRegistry;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessage message) {
        message.setSenderName(demoUserRegistry.getUsername(message.getSenderId()));
        message.setTimestamp(LocalDateTime.now());

        if (onlineUserTracker.isOnline(message.getReceiverId())) {
            messagingTemplate.convertAndSend("/queue/messages-" + message.getReceiverId(), message);
            message.setDelivered(true);
        } else {
            message.setDelivered(false);
        }

        chatMessageRepository.save(message);
    }

    @MessageMapping("/chat.fetch")
    public void fetchUndelivered(@Header("userId") String userId) {
        List<ChatMessage> pending = chatMessageRepository.findByReceiverIdAndDeliveredFalse(userId);
        for (ChatMessage m : pending) {
            messagingTemplate.convertAndSend("/queue/messages-" + userId, m);
            m.setDelivered(true);
        }
        chatMessageRepository.saveAll(pending);
    }
}
