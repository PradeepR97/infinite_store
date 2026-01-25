package com.infinitevision.infinite_store.controller;

import com.infinitevision.infinite_store.domain.model.enums.ChatMessage;
import com.infinitevision.infinite_store.dto.AdminChatListItemDTO;
import com.infinitevision.infinite_store.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;


    @MessageMapping("/chat/send")
    public void sendCustomerMessage(@Payload Map<String, Object> payload) {
        // PDF request body shows "UserId" and "message" (case varies) - accept both styles
        Object userIdRaw = payload.containsKey("UserId") ? payload.get("UserId") : payload.get("userId");
        long userId = Long.parseLong(String.valueOf(userIdRaw));
        String messageText = String.valueOf(payload.get("message"));

        ChatMessage saved = chatService.saveCustomerMessage(userId, messageText);

        // realtime: admin sees it
        messagingTemplate.convertAndSend("/topic/admin/messages", saved);
        // realtime: user gets confirmation + later admin replies
        messagingTemplate.convertAndSend("/topic/user/" + userId, saved);
        // realtime: admin chat list refresh
        messagingTemplate.convertAndSend("/topic/admin/chat-list", chatService.getAdminChatList());
    }


    @MessageMapping("/admin/chat/reply")
    public void sendAdminReply(@Payload Map<String, Object> payload) {
        long sessionId = Long.parseLong(String.valueOf(payload.get("sessionId")));
        String messageText = String.valueOf(payload.get("message"));

        ChatMessage saved = chatService.saveAdminReply(sessionId, messageText);
        long userId = saved.getUserId();

        messagingTemplate.convertAndSend("/topic/user/" + userId, saved);
        messagingTemplate.convertAndSend("/topic/admin/messages", saved);
        messagingTemplate.convertAndSend("/topic/admin/chat-list", chatService.getAdminChatList());
    }


    @MessageMapping("/admin/chat-list")
    public void publishAdminChatList() {
        messagingTemplate.convertAndSend("/topic/admin/chat-list", chatService.getAdminChatList());
    }

    // Helpers for UI/testing (history + admin list)
    @GetMapping("/messages/user/{userId}")
    public List<ChatMessage> getMessagesByUserId(@PathVariable Long userId) {
        return chatService.getMessagesByUserId(userId);
    }

    @GetMapping("/messages/session/{sessionId}")
    public List<ChatMessage> getMessagesBySessionId(@PathVariable Long sessionId) {
        return chatService.getMessagesBySessionId(sessionId);
    }

    @GetMapping("/admin/chat-list")
    public List<AdminChatListItemDTO> getAdminChatList() {
        return chatService.getAdminChatList();
    }
}
