package com.theara.shop.telegram;

import com.theara.shop.dto.request.CategoryRequest;
import com.theara.shop.dto.request.ProductRequest;
import com.theara.shop.entity.Customer;
import com.theara.shop.repository.*;
import com.theara.shop.service.CategoryService;
import com.theara.shop.service.ProductService;
import com.theara.shop.telegram.callbacks.CallbackAction;
import com.theara.shop.telegram.callbacks.CallbackData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.*;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the entire bot conversation by feeding fake {@link Update}s into the
 * {@link UpdateDispatcher} — no Telegram token required. Proves browse → cart →
 * checkout works and persists correctly. Runs against the local Postgres test DB.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BotFlowIntegrationTest {

    private static final long USER = 555L; // in private chats, user id == chat id

    @Autowired UpdateDispatcher dispatcher;
    @Autowired CategoryService categoryService;
    @Autowired ProductService productService;
    @Autowired CategoryRepository categoryRepository;
    @Autowired ProductRepository productRepository;
    @Autowired CustomerRepository customerRepository;
    @Autowired CartItemRepository cartItemRepository;
    @Autowired OrderRepository orderRepository;
    @Autowired BotSessionRepository botSessionRepository;
    @Autowired ProcessedUpdateRepository processedUpdateRepository;

    private Long categoryId;
    private Long firstProductId;

    @BeforeEach
    void seed() {
        cartItemRepository.deleteAll();
        orderRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        customerRepository.deleteAll();
        botSessionRepository.deleteAll();
        processedUpdateRepository.deleteAll();

        CategoryRequest cat = new CategoryRequest();
        cat.setName("Coffee");
        cat.setIcon("☕");
        categoryId = categoryService.createCategory(cat).getId();

        firstProductId = createProduct("Espresso", "1.80");
        createProduct("Cappuccino", "2.50");
        createProduct("Iced Latte", "3.00"); // 3 products, page-size=2 -> 2 pages
    }

    @Test
    void startCommandRegistersCustomerAndShowsCategories() {
        List<PartialBotApiMethod<?>> out = dispatcher.dispatch(textUpdate(1, "/start"));

        assertThat(out).hasSizeGreaterThanOrEqualTo(2);
        assertThat(textsOf(out)).anyMatch(t -> t.contains("Welcome"));
        assertThat(textsOf(out)).anyMatch(t -> t.contains("Categories"));
        assertThat(customerRepository.findByTelegramId(USER)).isPresent();
    }

    @Test
    void browsingPaginatesProducts() {
        dispatcher.dispatch(textUpdate(1, "/start"));

        EditMessageText page0 = first(dispatcher.dispatch(
                callbackUpdate(2, 10, CallbackData.of(CallbackAction.CAT, categoryId, 0L))), EditMessageText.class);
        assertThat(page0.getText()).contains("Coffee");
        // page indicator button "1/2" proves pagination math
        assertThat(page0.getReplyMarkup().getKeyboard().toString()).contains("1/2");

        EditMessageText page1 = first(dispatcher.dispatch(
                callbackUpdate(3, 10, CallbackData.of(CallbackAction.CAT, categoryId, 1L))), EditMessageText.class);
        assertThat(page1.getReplyMarkup().getKeyboard().toString()).contains("2/2");
    }

    @Test
    void addToCartUpdatesCartAndCount() {
        dispatcher.dispatch(textUpdate(1, "/start"));

        AnswerCallbackQuery ack = first(dispatcher.dispatch(
                callbackUpdate(2, 10, CallbackData.of(CallbackAction.ADD, firstProductId))), AnswerCallbackQuery.class);
        assertThat(ack.getText()).contains("Added");

        Long customerId = customerRepository.findByTelegramId(USER).orElseThrow().getId();
        assertThat(cartItemRepository.findByCustomerIdOrderByIdAsc(customerId)).hasSize(1);

        EditMessageText cart = first(dispatcher.dispatch(
                callbackUpdate(3, 10, CallbackData.of(CallbackAction.CART))), EditMessageText.class);
        assertThat(cart.getText()).contains("Espresso").contains("Total");
    }

    @Test
    void fullCheckoutPlacesOrderAndClearsCart() {
        dispatcher.dispatch(textUpdate(1, "/start"));
        dispatcher.dispatch(callbackUpdate(2, 10, CallbackData.of(CallbackAction.ADD, firstProductId)));
        dispatcher.dispatch(callbackUpdate(3, 10, CallbackData.of(CallbackAction.ADD, firstProductId))); // qty 2

        // begin checkout -> asks for address
        EditMessageText askAddr = first(dispatcher.dispatch(
                callbackUpdate(4, 10, CallbackData.of(CallbackAction.CHECKOUT))), EditMessageText.class);
        assertThat(askAddr.getText()).contains("address");

        // supply address -> asks for phone
        SendMessage askPhone = first(dispatcher.dispatch(textUpdate(5, "12 Main St")), SendMessage.class);
        assertThat(askPhone.getText()).contains("phone");

        // supply phone -> shows confirm summary
        SendMessage summary = first(dispatcher.dispatch(textUpdate(6, "012 345 678")), SendMessage.class);
        assertThat(summary.getText()).contains("Confirm").contains("12 Main St");

        // confirm -> order placed
        EditMessageText confirmed = first(dispatcher.dispatch(
                callbackUpdate(7, 11, CallbackData.of(CallbackAction.CONFIRM))), EditMessageText.class);
        assertThat(confirmed.getText()).contains("Order #").contains("placed");

        Long customerId = customerRepository.findByTelegramId(USER).orElseThrow().getId();
        assertThat(cartItemRepository.findByCustomerIdOrderByIdAsc(customerId)).isEmpty();
        assertThat(orderRepository.count()).isEqualTo(1);

        var order = orderRepository.findAll().get(0);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("3.60"); // 1.80 * 2
        assertThat(order.getDeliveryAddress()).isEqualTo("12 Main St");
        assertThat(order.getPhone()).isEqualTo("012 345 678");
    }

    @Test
    void checkoutWithEmptyCartIsRejected() {
        dispatcher.dispatch(textUpdate(1, "/start"));
        AnswerCallbackQuery ack = first(dispatcher.dispatch(
                callbackUpdate(2, 10, CallbackData.of(CallbackAction.CHECKOUT))), AnswerCallbackQuery.class);
        assertThat(ack.getText()).contains("empty");
        assertThat(orderRepository.count()).isZero();
    }

    @Test
    void duplicateUpdateIsIgnored() {
        dispatcher.dispatch(textUpdate(1, "/start"));
        dispatcher.dispatch(callbackUpdate(2, 10, CallbackData.of(CallbackAction.ADD, firstProductId)));

        // replay the exact same update id -> must be a no-op (no second cart unit)
        List<PartialBotApiMethod<?>> replay = dispatcher.dispatch(
                callbackUpdate(2, 10, CallbackData.of(CallbackAction.ADD, firstProductId)));
        assertThat(replay).isEmpty();

        Long customerId = customerRepository.findByTelegramId(USER).orElseThrow().getId();
        var lines = cartItemRepository.findByCustomerIdOrderByIdAsc(customerId);
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).getQuantity()).isEqualTo(1);
    }

    @Test
    void productWithUploadedImageIsSentAsPhoto() {
        productService.setImage(firstProductId,
                new MockMultipartFile("file", "espresso.png", "image/png", new byte[]{1, 2, 3, 4}));
        assertThat(productService.getProductById(firstProductId).isHasImage()).isTrue();

        dispatcher.dispatch(textUpdate(1, "/start"));
        List<PartialBotApiMethod<?>> out = dispatcher.dispatch(
                callbackUpdate(2, 10, CallbackData.of(CallbackAction.PROD, firstProductId)));

        // the text message is deleted and replaced by a photo message with the details as caption
        DeleteMessage del = first(out, DeleteMessage.class);
        assertThat(del.getMessageId()).isEqualTo(10);
        SendPhoto photo = first(out, SendPhoto.class);
        assertThat(photo.getCaption()).contains("Espresso");
    }

    // ---- helpers ----

    private Long createProduct(String name, String price) {
        ProductRequest p = new ProductRequest();
        p.setCategoryId(categoryId);
        p.setName(name);
        p.setPrice(new BigDecimal(price));
        p.setStockQty(100);
        return productService.createProduct(p).getId();
    }

    private Update textUpdate(int updateId, String text) {
        Message message = new Message();
        message.setMessageId(updateId);
        message.setText(text);
        message.setFrom(user());
        message.setChat(chat());
        Update update = new Update();
        update.setUpdateId(updateId);
        update.setMessage(message);
        return update;
    }

    private Update callbackUpdate(int updateId, int messageId, CallbackData data) {
        Message message = new Message();
        message.setMessageId(messageId);
        message.setChat(chat());
        message.setFrom(user());
        CallbackQuery query = new CallbackQuery();
        query.setId("cb-" + updateId);
        query.setFrom(user());
        query.setMessage(message);
        query.setData(data.encode());
        Update update = new Update();
        update.setUpdateId(updateId);
        update.setCallbackQuery(query);
        return update;
    }

    private User user() {
        User u = new User();
        u.setId(USER);
        u.setFirstName("Tester");
        u.setUserName("tester");
        u.setIsBot(false);
        return u;
    }

    private Chat chat() {
        Chat c = new Chat();
        c.setId(USER);
        c.setType("private");
        return c;
    }

    private List<String> textsOf(List<PartialBotApiMethod<?>> methods) {
        return methods.stream()
                .filter(SendMessage.class::isInstance)
                .map(m -> ((SendMessage) m).getText())
                .toList();
    }

    private <T> T first(List<PartialBotApiMethod<?>> methods, Class<T> type) {
        return methods.stream().filter(type::isInstance).map(type::cast).findFirst()
                .orElseThrow(() -> new AssertionError("No " + type.getSimpleName() + " in: " + methods));
    }
}
