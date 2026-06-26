package com.theara.shop.telegram.handlers;

import com.theara.shop.entity.BotSession;
import com.theara.shop.service.ProductService;
import com.theara.shop.telegram.BotReplies;
import com.theara.shop.telegram.FileDownloader;
import com.theara.shop.telegram.session.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.PartialBotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;

import java.util.Comparator;
import java.util.List;

/**
 * Handles a photo an admin sends while in the AWAITING_PRODUCT_IMAGE state:
 * downloads the largest size from Telegram, stores it (base64) on the target
 * product, and caches its file_id so future sends are instant.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminPhotoHandler {
    // ObjectProvider keeps this lazy: the downloader (ShopBot) only exists when the
    // bot is configured, and resolving it here avoids a constructor cycle.
    private final ObjectProvider<FileDownloader> downloaderProvider;
    private final ProductService productService;
    private final SessionService sessionService;

    public List<PartialBotApiMethod<?>> handle(Message message, BotSession session) {
        Long chatId = message.getChatId();
        Long productId = session.getTmpProductId();

        PhotoSize largest = message.getPhoto().stream()
                .max(Comparator.comparingInt(s -> s.getFileSize() != null ? s.getFileSize() : 0))
                .orElse(null);
        if (productId == null || largest == null) {
            sessionService.reset(chatId);
            return reply(chatId, "Couldn't read that image. Try /setimage <id> again.");
        }

        FileDownloader downloader = downloaderProvider.getIfAvailable();
        if (downloader == null) {
            return reply(chatId, "Image upload is unavailable right now.");
        }

        try {
            FileDownloader.Downloaded file = downloader.download(largest.getFileId());
            productService.setImage(productId, file.contentType(), file.bytes());
            productService.cacheTelegramFileId(productId, largest.getFileId()); // reuse instantly
            sessionService.reset(chatId);
            log.info("Admin set image for product #{} ({} bytes)", productId, file.bytes().length);
            return reply(chatId, "✅ Image saved for product #" + productId + ".");
        } catch (RuntimeException ex) {
            sessionService.reset(chatId);
            log.warn("Admin image upload failed for product #{}: {}", productId, ex.getMessage());
            return reply(chatId, "Failed to save the image. Please try again.");
        }
    }

    private List<PartialBotApiMethod<?>> reply(Long chatId, String text) {
        return List.<PartialBotApiMethod<?>>of(BotReplies.send(chatId, text));
    }
}
