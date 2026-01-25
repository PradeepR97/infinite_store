package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.ChatMessage;
import com.infinitevision.infinite_store.domain.model.enums.ChatSession;
import com.infinitevision.infinite_store.dto.AdminChatListItemDTO;
import com.infinitevision.infinite_store.repository.ChatMessageRepository;
import com.infinitevision.infinite_store.repository.ChatSessionRepository;
import com.infinitevision.infinite_store.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    private ChatSession getOrCreateSession(Long userId) {
        // Keep existing validation behavior (doc mentions 404 User Not Found cases)
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return chatSessionRepository.findByUserId(userId)
                .orElseGet(() -> chatSessionRepository.save(new ChatSession(userId)));
    }

    // Roll 18: CUSTOMER -> ADMIN (stored + realtime)
    public ChatMessage saveCustomerMessage(Long userId, String messageText) {
        ChatSession session = getOrCreateSession(userId);

        ChatMessage message = new ChatMessage();
        message.setSessionId(session.getId());
        message.setUserId(userId);
        message.setSender("CUSTOMER");
        message.setMessage(messageText);
        message.setTimestamp(LocalDateTime.now());

        return chatMessageRepository.save(message);
    }

    // Roll 19: ADMIN reply by sessionId (stored + realtime)
    public ChatMessage saveAdminReply(Long sessionId, String messageText) {
        ChatSession session = chatSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Invalid chat session: " + sessionId));

        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setUserId(session.getUserId());
        message.setSender("ADMIN");
        message.setMessage(messageText);
        message.setTimestamp(LocalDateTime.now());

        return chatMessageRepository.save(message);
    }

    // Get all messages for a specific user (both sent and received)
    public List<ChatMessage> getMessagesByUserId(Long userId) {
        return chatMessageRepository.findByUserIdOrderByTimestampAsc(userId);
    }

    public List<ChatMessage> getMessagesBySessionId(Long sessionId) {
        return chatMessageRepository.findBySessionIdOrderByTimestampAsc(sessionId);
    }

    // Roll 20: Admin chat list (latest message per session)
    public List<AdminChatListItemDTO> getAdminChatList() {
        List<ChatSession> sessions = chatSessionRepository.findAll();
        if (sessions.isEmpty()) {
            return List.of();
        }

        // Map: sessionId -> latest message (by timestamp desc)
        Map<Long, ChatMessage> latestBySession = new HashMap<>();
        for (ChatMessage m : chatMessageRepository.findAllByOrderByTimestampDesc()) {
            if (!latestBySession.containsKey(m.getSessionId())) {
                latestBySession.put(m.getSessionId(), m);
            }
        }

        List<AdminChatListItemDTO> items = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        for (ChatSession s : sessions) {
            ChatMessage last = latestBySession.get(s.getId());
            if (last == null) continue; // ignore empty sessions

            items.add(new AdminChatListItemDTO(
                    s.getId(),
                    s.getUserId(),
                    last.getMessage(),
                    last.getTimestamp() == null ? null : last.getTimestamp().format(fmt),
                    s.getStatus()
            ));
        }

        // Sort latest-first
        items.sort((a, b) -> b.getLastMessageTime().compareTo(a.getLastMessageTime()));
        return items;
    }
}
