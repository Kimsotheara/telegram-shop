package com.theara.shop.telegram.handlers;

import com.theara.shop.config.BotProperties;
import com.theara.shop.constant.BotState;
import com.theara.shop.dto.response.CartView;
import com.theara.shop.entity.BotSession;
import com.theara.shop.entity.Category;
import com.theara.shop.entity.Customer;
import com.theara.shop.entity.Order;
import com.theara.shop.entity.Product;
import com.theara.shop.service.CartService;
import com.theara.shop.service.CategoryService;
import com.theara.shop.service.OrderService;
import com.theara.shop.service.ProductService;
import com.theara.shop.telegram.BotReplies;
import com.theara.shop.telegram.ProductPhoto;
import com.theara.shop.telegram.TextRenderer;
import com.theara.shop.telegram.callbacks.CallbackData;
import com.theara.shop.telegram.keyboards.KeyboardFactory;
import com.theara.shop.telegram.session.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

/** Handles inline-button presses — navigation, cart, checkout, and product photos. */
@Slf4j
@Component
@RequiredArgsConstructor
public class CallbackHandler {
    private final CategoryService categoryService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final SessionService sessionService;
    private final KeyboardFactory keyboards;
    private final TextRenderer text;
    private final ProductPhoto productPhoto;
    private final BotProperties props;

    public List<PartialBotApiMethod<?>> handle(CallbackQuery query, Customer customer) {
        CallbackData cd = CallbackData.parse(query.getData());
        Message message = (Message) query.getMessage();
        Long chatId = message.getChatId();
        Integer messageId = message.getMessageId();
        // A text message can be edited in place; a photo message cannot become text,
        // so for those we delete + send a fresh message instead.
        boolean fromPhoto = message.hasPhoto();
        String queryId = query.getId();
        Long customerId = customer.getId();

        try {
            return switch (cd.action()) {
                case HOME -> showCategories(chatId, messageId, fromPhoto, queryId, customerId);
                case CAT -> showProducts(chatId, messageId, fromPhoto, queryId, customerId, cd);
                case PROD -> showProduct(chatId, messageId, fromPhoto, queryId, cd.arg0());
                case ADD -> addToCart(queryId, customerId, cd.arg0());
                case CART -> view(chatId, messageId, fromPhoto, text.cart(cartService.getCart(customerId)),
                        keyboards.cart(cartService.getCart(customerId)), BotReplies.answer(queryId));
                case INC -> changeQty(chatId, messageId, fromPhoto, queryId, customerId, cd.arg0(), 1);
                case DEC -> changeQty(chatId, messageId, fromPhoto, queryId, customerId, cd.arg0(), -1);
                case REM -> removeLine(chatId, messageId, fromPhoto, queryId, customerId, cd.arg0());
                case CLEAR -> clearCart(chatId, messageId, fromPhoto, queryId, customerId);
                case CHECKOUT -> startCheckout(chatId, messageId, fromPhoto, queryId, customerId);
                case CONFIRM -> confirmOrder(chatId, messageId, fromPhoto, queryId, customerId);
                case CANCEL -> cancelCheckout(chatId, messageId, fromPhoto, queryId, customerId);
                case NOOP -> one(BotReplies.answer(queryId));
            };
        } catch (ResponseStatusException ex) {
            return one(BotReplies.answer(queryId, ex.getReason(), true));
        }
    }

    private List<PartialBotApiMethod<?>> showCategories(Long chatId, Integer messageId, boolean fromPhoto,
                                                        String queryId, Long customerId) {
        List<Category> categories = categoryService.getActiveCategories();
        int count = cartService.getCart(customerId).itemCount();
        return view(chatId, messageId, fromPhoto, text.categories(),
                keyboards.categories(categories, count), BotReplies.answer(queryId));
    }

    private List<PartialBotApiMethod<?>> showProducts(Long chatId, Integer messageId, boolean fromPhoto,
                                                      String queryId, Long customerId, CallbackData cd) {
        Long categoryId = cd.arg0();
        int pageIdx = cd.arg1() != null ? cd.arg1().intValue() : 0;
        Category category = categoryService.requireById(categoryId);
        Page<Product> page = productService.pageByCategory(categoryId, pageIdx, props.getPageSize());
        int count = cartService.getCart(customerId).itemCount();
        String body = page.isEmpty() ? text.emptyCategory() : text.productList(category);
        return view(chatId, messageId, fromPhoto, body,
                keyboards.productList(categoryId, page, count), BotReplies.answer(queryId));
    }

    private List<PartialBotApiMethod<?>> showProduct(Long chatId, Integer messageId, boolean fromPhoto,
                                                     String queryId, Long productId) {
        Product product = productService.requireById(productId);
        InlineKeyboardMarkup kb = keyboards.productDetail(product);
        if (productPhoto.has(product)) {
            // Replace the current message with a photo message (caption carries the details).
            return List.<PartialBotApiMethod<?>>of(
                    BotReplies.delete(chatId, messageId),
                    productPhoto.build(chatId, product, text.productDetail(product), kb),
                    BotReplies.answer(queryId));
        }
        return view(chatId, messageId, fromPhoto, text.productDetail(product), kb, BotReplies.answer(queryId));
    }

    private List<PartialBotApiMethod<?>> addToCart(String queryId, Long customerId, Long productId) {
        cartService.addToCart(customerId, productId);
        return one(BotReplies.answer(queryId, "✅ Added to cart", false));
    }

    private List<PartialBotApiMethod<?>> changeQty(Long chatId, Integer messageId, boolean fromPhoto,
                                                   String queryId, Long customerId, Long productId, int delta) {
        CartView v = cartService.changeQuantity(customerId, productId, delta);
        return view(chatId, messageId, fromPhoto, text.cart(v), keyboards.cart(v), BotReplies.answer(queryId));
    }

    private List<PartialBotApiMethod<?>> removeLine(Long chatId, Integer messageId, boolean fromPhoto,
                                                    String queryId, Long customerId, Long productId) {
        CartView v = cartService.removeFromCart(customerId, productId);
        return view(chatId, messageId, fromPhoto, text.cart(v), keyboards.cart(v),
                BotReplies.answer(queryId, "Removed", false));
    }

    private List<PartialBotApiMethod<?>> clearCart(Long chatId, Integer messageId, boolean fromPhoto,
                                                   String queryId, Long customerId) {
        cartService.clear(customerId);
        CartView v = cartService.getCart(customerId);
        return view(chatId, messageId, fromPhoto, text.cart(v), keyboards.cart(v),
                BotReplies.answer(queryId, "Cart cleared", false));
    }

    private List<PartialBotApiMethod<?>> startCheckout(Long chatId, Integer messageId, boolean fromPhoto,
                                                       String queryId, Long customerId) {
        CartView v = cartService.getCart(customerId);
        if (v.isEmpty()) {
            return one(BotReplies.answer(queryId, "Your cart is empty", true));
        }
        BotSession session = sessionService.get(chatId);
        session.setState(BotState.AWAITING_ADDRESS);
        session.setTmpAddress(null);
        session.setTmpPhone(null);
        sessionService.save(session);
        return view(chatId, messageId, fromPhoto, text.askAddress(), keyboards.cancelOnly(),
                BotReplies.answer(queryId));
    }

    private List<PartialBotApiMethod<?>> confirmOrder(Long chatId, Integer messageId, boolean fromPhoto,
                                                      String queryId, Long customerId) {
        BotSession session = sessionService.get(chatId);
        Order order = orderService.placeOrderFromCart(
                customerId, session.getTmpAddress(), session.getTmpPhone(), null);
        sessionService.reset(chatId);
        return view(chatId, messageId, fromPhoto, text.orderConfirmation(order), null,
                BotReplies.answer(queryId, "Order placed ✅", false));
    }

    private List<PartialBotApiMethod<?>> cancelCheckout(Long chatId, Integer messageId, boolean fromPhoto,
                                                        String queryId, Long customerId) {
        sessionService.reset(chatId);
        List<Category> categories = categoryService.getActiveCategories();
        int count = cartService.getCart(customerId).itemCount();
        return view(chatId, messageId, fromPhoto, text.checkoutCancelled(),
                keyboards.categories(categories, count), BotReplies.answer(queryId));
    }

    /**
     * Render a text view: edit the current message in place, unless it's a photo
     * message (which can't hold text) — then delete it and send a fresh one.
     */
    private List<PartialBotApiMethod<?>> view(Long chatId, Integer messageId, boolean fromPhoto,
                                              String body, InlineKeyboardMarkup kb, AnswerCallbackQuery answer) {
        if (fromPhoto) {
            return List.<PartialBotApiMethod<?>>of(
                    BotReplies.delete(chatId, messageId),
                    BotReplies.send(chatId, body, kb),
                    answer);
        }
        return List.<PartialBotApiMethod<?>>of(BotReplies.edit(chatId, messageId, body, kb), answer);
    }

    private List<PartialBotApiMethod<?>> one(PartialBotApiMethod<?> method) {
        return List.<PartialBotApiMethod<?>>of(method);
    }
}
