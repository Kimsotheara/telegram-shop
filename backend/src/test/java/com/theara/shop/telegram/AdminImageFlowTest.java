package com.theara.shop.telegram;

import com.theara.shop.constant.BotState;
import com.theara.shop.dto.request.CategoryRequest;
import com.theara.shop.dto.request.ProductRequest;
import com.theara.shop.entity.BotSession;
import com.theara.shop.entity.Product;
import com.theara.shop.repository.*;
import com.theara.shop.service.CategoryService;
import com.theara.shop.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.*;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the in-bot admin image upload: /setimage &lt;id&gt; then sending a photo
 * stores the image (base64) on the product and caches its file_id. A stub
 * {@link FileDownloader} stands in for the real Telegram download.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "bot.admin-ids=555")
@Import(AdminImageFlowTest.StubDownloaderConfig.class)
class AdminImageFlowTest {

    private static final long ADMIN = 555L;
    static final byte[] FAKE_JPEG = {(byte) 0xFF, (byte) 0xD8, 1, 2, 3};

    @TestConfiguration
    static class StubDownloaderConfig {
        @Bean
        FileDownloader fileDownloader() {
            return fileId -> new FileDownloader.Downloaded(FAKE_JPEG, "image/jpeg");
        }
    }

    @Autowired UpdateDispatcher dispatcher;
    @Autowired CategoryService categoryService;
    @Autowired ProductService productService;
    @Autowired CategoryRepository categoryRepository;
    @Autowired ProductRepository productRepository;
    @Autowired CustomerRepository customerRepository;
    @Autowired BotSessionRepository botSessionRepository;
    @Autowired ProcessedUpdateRepository processedUpdateRepository;

    private Long productId;

    @BeforeEach
    void seed() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        customerRepository.deleteAll();
        botSessionRepository.deleteAll();
        processedUpdateRepository.deleteAll();

        CategoryRequest cat = new CategoryRequest();
        cat.setName("Coffee");
        Long categoryId = categoryService.createCategory(cat).getId();

        ProductRequest p = new ProductRequest();
        p.setCategoryId(categoryId);
        p.setName("Espresso");
        p.setPrice(new BigDecimal("1.80"));
        p.setStockQty(10);
        productId = productService.createProduct(p).getId();
    }

    @Test
    void adminSetsProductImageBySendingPhoto() {
        // 1) /setimage <id> arms the flow
        SendMessage prompt = first(dispatcher.dispatch(textUpdate(1, "/setimage " + productId)));
        assertThat(prompt.getText()).contains("Send the photo");

        BotSession session = botSessionRepository.findByChatId(ADMIN).orElseThrow();
        assertThat(session.getState()).isEqualTo(BotState.AWAITING_PRODUCT_IMAGE);
        assertThat(session.getTmpProductId()).isEqualTo(productId);

        // 2) admin sends a photo -> image stored + file_id cached + state reset
        SendMessage done = first(dispatcher.dispatch(photoUpdate(2, "TELEGRAM_FILE_ID")));
        assertThat(done.getText()).contains("saved");

        Product product = productRepository.findById(productId).orElseThrow();
        assertThat(product.getImage()).startsWith("data:image/jpeg;base64,");
        assertThat(product.getTelegramFileId()).isEqualTo("TELEGRAM_FILE_ID");
        assertThat(botSessionRepository.findByChatId(ADMIN).orElseThrow().getState()).isEqualTo(BotState.IDLE);
    }

    @Test
    void nonAdminCannotUseSetImage() {
        SendMessage reply = first(dispatcher.dispatch(textUpdateFrom(1, 999L, "/setimage " + productId)));
        assertThat(reply.getText()).doesNotContain("Send the photo");
        assertThat(botSessionRepository.findByChatId(999L)).isEmpty();
    }

    // ---- helpers ----

    private Update textUpdate(int id, String text) {
        return textUpdateFrom(id, ADMIN, text);
    }

    private Update textUpdateFrom(int id, long userId, String text) {
        Message message = new Message();
        message.setMessageId(id);
        message.setText(text);
        message.setFrom(user(userId));
        message.setChat(chat(userId));
        Update update = new Update();
        update.setUpdateId(id);
        update.setMessage(message);
        return update;
    }

    private Update photoUpdate(int id, String fileId) {
        PhotoSize size = new PhotoSize();
        size.setFileId(fileId);
        size.setFileSize(FAKE_JPEG.length);
        Message message = new Message();
        message.setMessageId(id);
        message.setFrom(user(ADMIN));
        message.setChat(chat(ADMIN));
        message.setPhoto(List.of(size));
        Update update = new Update();
        update.setUpdateId(id);
        update.setMessage(message);
        return update;
    }

    private User user(long id) {
        User u = new User();
        u.setId(id);
        u.setFirstName("Admin");
        u.setIsBot(false);
        return u;
    }

    private Chat chat(long id) {
        Chat c = new Chat();
        c.setId(id);
        c.setType("private");
        return c;
    }

    private SendMessage first(List<PartialBotApiMethod<?>> methods) {
        return methods.stream().filter(SendMessage.class::isInstance).map(SendMessage.class::cast)
                .findFirst().orElseThrow(() -> new AssertionError("No SendMessage in: " + methods));
    }
}
