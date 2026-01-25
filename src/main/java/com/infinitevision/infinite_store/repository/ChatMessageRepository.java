package com.infinitevision.infinite_store.repository;

import com.infinitevision.infinite_store.domain.model.enums.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Find all messages for a specific user (both sent and received)
    List<ChatMessage> findByUserIdOrderByTimestampAsc(Long userId);

    // Find all messages for a specific session (admin reply uses sessionId in PDF)
    List<ChatMessage> findBySessionIdOrderByTimestampAsc(Long sessionId);

    // Latest message per session (used for admin chat list)
    Optional<ChatMessage> findTopBySessionIdOrderByTimestampDesc(Long sessionId);

    // For building admin chat list (latest-first)
    List<ChatMessage> findAllByOrderByTimestampDesc();
}

