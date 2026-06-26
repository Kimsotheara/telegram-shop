package com.theara.shop.telegram.handlers;

import com.theara.shop.constant.BotState;
import com.theara.shop.dto.response.CartView;
import com.theara.shop.entity.BotSession;
import com.theara.shop.entity.Customer;
import com.theara.shop.service.CartService;
import com.theara.shop.telegram.BotReplies;
import com.theara.shop.telegram.TextRenderer;
import com.theara.shop.telegram.keyboards.KeyboardFactory;
import com.theara.shop.telegram.session.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;

/**
 * Handles plain text typed while a checkout conversation is in progress.
 * The current step lives in {@link BotSession}; each reply advances the FSM.
 */
@Component
@RequiredArgsConstructor
public class TextHandler {
    private final CartService cartService;
    private final SessionService sessionService;
    private final KeyboardFactory keyboards;
    private final TextRenderer text;

    public List<PartialBotApiMethod<?>> handle(Message message, Customer customer, BotSession session) {
        Long chatId = message.getChatId();
        String input = message.getText().trim();

        return switch (session.getState()) {
            case AWAITING_ADDRESS -> captureAddress(chatId, session, input);
            case AWAITING_PHONE -> capturePhone(chatId, customer, session, input);
            case CONFIRMING -> List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                    "Please tap ✅ Confirm or ❌ Cancel above to finish your order."));
            case AWAITING_PRODUCT_IMAGE -> List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                    "Please send a <b>photo</b> for this product, or /cancel."));
            case IDLE -> List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                    "Use /menu to start shopping or /help for options."));
        };
    }

    private List<PartialBotApiMethod<?>> captureAddress(Long chatId, BotSession session, String input) {
        session.setTmpAddress(input);
        session.setState(BotState.AWAITING_PHONE);
        sessionService.save(session);
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, text.askPhone(), keyboards.cancelOnly()));
    }

    private List<PartialBotApiMethod<?>> capturePhone(Long chatId, Customer customer, BotSession session, String input) {
        session.setTmpPhone(input);
        session.setState(BotState.CONFIRMING);
        sessionService.save(session);
        CartView view = cartService.getCart(customer.getId());
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                text.orderSummary(view, session.getTmpAddress(), input),
                keyboards.checkoutConfirm()));
    }
}
