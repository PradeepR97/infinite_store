package com.infinitevision.infinite_store.repository;

import com.infinitevision.infinite_store.domain.model.enums.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSessionRepository
        extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findByUserIdAndActiveTrue(Long userId);
}



