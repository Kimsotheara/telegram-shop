package com.theara.shop.telegram.session;

import com.theara.shop.constant.BotState;
import com.theara.shop.entity.BotSession;
import com.theara.shop.repository.BotSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Loads/saves the per-chat conversation state used to drive the checkout flow. */
@Service
@RequiredArgsConstructor
public class SessionService {
    private final BotSessionRepository repository;

    @Transactional
    public BotSession get(Long chatId) {
        return repository.findByChatId(chatId).orElseGet(() -> {
            BotSession session = new BotSession();
            session.setChatId(chatId);
            session.setState(BotState.IDLE);
            return repository.save(session);
        });
    }

    @Transactional
    public BotSession save(BotSession session) {
        return repository.save(session);
    }

    @Transactional
    public void reset(Long chatId) {
        BotSession session = get(chatId);
        session.reset();
        repository.save(session);
    }
}
