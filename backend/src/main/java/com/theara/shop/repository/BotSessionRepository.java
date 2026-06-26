package com.theara.shop.repository;

import com.theara.shop.entity.BotSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BotSessionRepository extends JpaRepository<BotSession, Long> {
    Optional<BotSession> findByChatId(Long chatId);
}
