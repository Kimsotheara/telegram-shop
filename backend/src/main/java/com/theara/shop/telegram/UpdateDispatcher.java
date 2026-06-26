package com.theara.shop.telegram;

import com.theara.shop.config.BotProperties;
import com.theara.shop.constant.BotState;
import com.theara.shop.entity.BotSession;
import com.theara.shop.entity.Customer;
import com.theara.shop.entity.ProcessedUpdate;
import com.theara.shop.repository.ProcessedUpdateRepository;
import com.theara.shop.service.CustomerService;
import com.theara.shop.telegram.handlers.AdminPhotoHandler;
import com.theara.shop.telegram.handlers.CallbackHandler;
import com.theara.shop.telegram.handlers.CommandHandler;
import com.theara.shop.telegram.handlers.TextHandler;
import com.theara.shop.telegram.session.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Transport-agnostic entry point. Both the long-polling {@link ShopBot} and a
 * future webhook controller call {@link #dispatch(Update)} — keeping all routing
 * logic in one place so switching transports requires no handler changes.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateDispatcher {
    private final CustomerService customerService;
    private final SessionService sessionService;
    private final ProcessedUpdateRepository processedUpdates;
    private final CommandHandler commandHandler;
    private final CallbackHandler callbackHandler;
    private final TextHandler textHandler;
    private final AdminPhotoHandler adminPhotoHandler;
    private final BotProperties props;

    public List<PartialBotApiMethod<?>> dispatch(Update update) {
        if (update.getUpdateId() != null && isDuplicate(update.getUpdateId().longValue())) {
            log.debug("Skipping already-processed update {}", update.getUpdateId());
            return List.<PartialBotApiMethod<?>>of();
        }

        try {
            if (update.hasCallbackQuery()) {
                return onCallback(update.getCallbackQuery());
            }
            if (update.hasMessage() && update.getMessage().hasPhoto()) {
                return onPhoto(update.getMessage());
            }
            if (update.hasMessage() && update.getMessage().hasText()) {
                return onText(update.getMessage());
            }
        } catch (Exception ex) {
            log.error("Failed to handle update {}", update.getUpdateId(), ex);
        }
        return List.<PartialBotApiMethod<?>>of();
    }

    private List<PartialBotApiMethod<?>> onCallback(CallbackQuery query) {
        Customer customer = upsert(query.getFrom());
        return callbackHandler.handle(query, customer);
    }

    private List<PartialBotApiMethod<?>> onText(Message message) {
        Customer customer = upsert(message.getFrom());
        String text = message.getText().trim();
        if (text.startsWith("/")) {
            return commandHandler.handle(message, customer);
        }
        BotSession session = sessionService.get(message.getChatId());
        if (session.getState() != BotState.IDLE) {
            return textHandler.handle(message, customer, session);
        }
        return commandHandler.handle(message, customer); // falls through to the "didn't catch that" hint
    }

    /** A photo only matters when an admin is mid-upload (AWAITING_PRODUCT_IMAGE); otherwise ignore it. */
    private List<PartialBotApiMethod<?>> onPhoto(Message message) {
        Customer customer = upsert(message.getFrom());
        BotSession session = sessionService.get(message.getChatId());
        if (props.isAdmin(customer.getTelegramId()) && session.getState() == BotState.AWAITING_PRODUCT_IMAGE) {
            return adminPhotoHandler.handle(message, session);
        }
        return List.<PartialBotApiMethod<?>>of();
    }

    private Customer upsert(User user) {
        return customerService.upsert(user.getId(), user.getFirstName(), user.getLastName(), user.getUserName());
    }

    /** Records the update id; returns true if it had already been seen. */
    private boolean isDuplicate(Long updateId) {
        if (processedUpdates.existsById(updateId)) {
            return true;
        }
        try {
            processedUpdates.save(new ProcessedUpdate(updateId, LocalDateTime.now()));
            return false;
        } catch (DataIntegrityViolationException race) {
            // Concurrent delivery inserted it first.
            return true;
        }
    }
}
