package com.theara.shop.telegram;

import com.theara.shop.config.BotProperties;
import com.theara.shop.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

/**
 * Long-polling Telegram bot. Registered automatically by the telegrambots Spring
 * starter when a valid token is present. All routing lives in {@link UpdateDispatcher},
 * so a webhook controller could reuse it unchanged.
 *
 * <p>Guarded by a real token so the REST API + Swagger still boot during local
 * development before BotFather setup.
 */
@Slf4j
@Component
@ConditionalOnExpression(
        "'${bot.enabled:true}' == 'true' "
                + "and '${bot.mode:long-polling}' == 'long-polling' "
                + "and '${bot.token:}'.length() > 20 "
                + "and '${bot.token:}' != 'PUT-YOUR-TOKEN-HERE'")
public class ShopBot extends TelegramLongPollingBot implements FileDownloader {
    private final BotProperties props;
    private final UpdateDispatcher dispatcher;
    private final ProductService productService;

    public ShopBot(BotProperties props, UpdateDispatcher dispatcher, ProductService productService) {
        super(props.getToken());
        this.props = props;
        this.dispatcher = dispatcher;
        this.productService = productService;
        log.info("ShopBot initialised for @{}", props.getUsername());
    }

    @Override
    public String getBotUsername() {
        return props.getUsername();
    }

    @Override
    public void onUpdateReceived(Update update) {
        for (PartialBotApiMethod<?> method : dispatcher.dispatch(update)) {
            try {
                if (method instanceof SendPhoto photo) {
                    sendPhoto(photo);
                } else if (method instanceof BotApiMethod<?> apiMethod) {
                    execute(apiMethod);
                }
            } catch (TelegramApiException ex) {
                // "message is not modified" is a benign no-op edit; log the rest.
                if (ex.getMessage() == null || !ex.getMessage().contains("message is not modified")) {
                    log.warn("Telegram execute failed: {}", ex.getMessage());
                }
            }
        }
    }

    /** Send a product photo and, the first time, cache the file_id Telegram returns. */
    private void sendPhoto(SendPhoto photo) throws TelegramApiException {
        Message sent = execute(photo);
        if (photo instanceof CacheablePhoto cacheable && cacheable.getProductId() != null
                && sent != null && sent.hasPhoto()) {
            largestFileId(sent.getPhoto())
                    .ifPresent(fileId -> productService.cacheTelegramFileId(cacheable.getProductId(), fileId));
        }
    }

    private java.util.Optional<String> largestFileId(List<PhotoSize> sizes) {
        return sizes.stream()
                .max(Comparator.comparingInt(s -> s.getFileSize() != null ? s.getFileSize() : 0))
                .map(PhotoSize::getFileId);
    }

    /** Fetch a Telegram file's bytes (used for admin photo uploads). */
    @Override
    public Downloaded download(String fileId) {
        try {
            org.telegram.telegrambots.meta.api.objects.File file = execute(new GetFile(fileId));
            try (InputStream in = downloadFileAsStream(file)) {
                return new Downloaded(in.readAllBytes(), contentTypeFor(file.getFilePath()));
            }
        } catch (TelegramApiException | IOException e) {
            throw new IllegalStateException("Failed to download Telegram file", e);
        }
    }

    private String contentTypeFor(String path) {
        String p = path == null ? "" : path.toLowerCase();
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".webp")) return "image/webp";
        if (p.endsWith(".gif")) return "image/gif";
        return "image/jpeg"; // Telegram delivers compressed photos as JPEG
    }
}
