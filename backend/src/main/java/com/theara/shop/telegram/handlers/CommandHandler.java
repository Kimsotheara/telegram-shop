package com.theara.shop.telegram.handlers;

import com.theara.shop.config.BotProperties;
import com.theara.shop.constant.BotState;
import com.theara.shop.dto.response.CartView;
import com.theara.shop.entity.BotSession;
import com.theara.shop.entity.Category;
import com.theara.shop.entity.Customer;
import com.theara.shop.service.CartService;
import com.theara.shop.service.CategoryService;
import com.theara.shop.service.ProductService;
import com.theara.shop.telegram.BotReplies;
import com.theara.shop.telegram.TextRenderer;
import com.theara.shop.telegram.keyboards.KeyboardFactory;
import com.theara.shop.telegram.session.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;

/** Handles slash commands: shopper (/start, /menu, /cart, /help, /cancel) and admin (/setimage). */
@Component
@RequiredArgsConstructor
public class CommandHandler {
    private final CategoryService categoryService;
    private final CartService cartService;
    private final ProductService productService;
    private final SessionService sessionService;
    private final KeyboardFactory keyboards;
    private final TextRenderer text;
    private final BotProperties props;

    public List<PartialBotApiMethod<?>> handle(Message message, Customer customer) {
        Long chatId = message.getChatId();
        String command = message.getText().trim().split("\\s+")[0].toLowerCase();

        return switch (command) {
            case "/start" -> start(chatId, customer);
            case "/menu", "/shop" -> menu(chatId, customer);
            case "/cart" -> cart(chatId, customer);
            case "/help" -> help(chatId);
            case "/cancel" -> cancel(chatId);
            case "/setimage" -> setImage(message, customer);
            default -> List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                    "I didn't catch that. Use /menu to shop or /help for options."));
        };
    }

    private List<PartialBotApiMethod<?>> cancel(Long chatId) {
        sessionService.reset(chatId);
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, "Cancelled."));
    }

    /** Admin only: /setimage &lt;productId&gt; → then the admin sends a photo. */
    private List<PartialBotApiMethod<?>> setImage(Message message, Customer customer) {
        Long chatId = message.getChatId();
        if (!props.isAdmin(customer.getTelegramId())) {
            return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                    "I didn't catch that. Use /menu to shop or /help for options."));
        }
        String[] parts = message.getText().trim().split("\\s+");
        if (parts.length < 2) {
            return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, "Usage: /setimage <productId>"));
        }
        long productId;
        try {
            productId = Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, "Product id must be a number."));
        }
        try {
            productService.requireById(productId);
        } catch (ResponseStatusException e) {
            return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, "Product #" + productId + " not found."));
        }
        BotSession session = sessionService.get(chatId);
        session.setState(BotState.AWAITING_PRODUCT_IMAGE);
        session.setTmpProductId(productId);
        sessionService.save(session);
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId,
                "📷 Send the photo for product #" + productId + " now. Send /cancel to abort."));
    }

    private List<PartialBotApiMethod<?>> start(Long chatId, Customer customer) {
        List<Category> categories = categoryService.getActiveCategories();
        int count = cartService.getCart(customer.getId()).itemCount();
        return List.<PartialBotApiMethod<?>>of(
                BotReplies.send(chatId, text.welcome(customer.getFirstName())),
                BotReplies.send(chatId, text.categories(), keyboards.categories(categories, count)));
    }

    private List<PartialBotApiMethod<?>> menu(Long chatId, Customer customer) {
        List<Category> categories = categoryService.getActiveCategories();
        int count = cartService.getCart(customer.getId()).itemCount();
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, text.categories(), keyboards.categories(categories, count)));
    }

    private List<PartialBotApiMethod<?>> cart(Long chatId, Customer customer) {
        CartView view = cartService.getCart(customer.getId());
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, text.cart(view), keyboards.cart(view)));
    }

    private List<PartialBotApiMethod<?>> help(Long chatId) {
        String body = """
                <b>How to shop</b>
                /menu — browse categories and products
                /cart — view your cart and check out
                /help — show this message

                Add items with ➕, adjust quantities in the cart, then tap ✅ Checkout.""";
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, body));
    }
}
