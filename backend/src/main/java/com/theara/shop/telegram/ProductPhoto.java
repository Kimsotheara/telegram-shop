package com.theara.shop.telegram;

import com.theara.shop.entity.Product;
import com.theara.shop.service.ImageCodec;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.io.ByteArrayInputStream;

/**
 * Resolves a product's photo for sending, in priority order:
 * cached Telegram file_id → uploaded base64 image → external URL.
 */
@Component
public class ProductPhoto {

    public boolean has(Product product) {
        return product.getTelegramFileId() != null
                || product.getImage() != null
                || (product.getImageUrl() != null && !product.getImageUrl().isBlank());
    }

    /** Build the SendPhoto. productId is set only when we still need to cache a file_id. */
    public CacheablePhoto build(Long chatId, Product product, String caption, InlineKeyboardMarkup markup) {
        if (product.getTelegramFileId() != null) {
            InputFile byId = new InputFile().setMedia(product.getTelegramFileId());
            return new CacheablePhoto(chatId, byId, caption, markup, null); // already cached
        }
        if (product.getImage() != null) {
            ImageCodec.Image decoded = ImageCodec.decode(product.getImage());
            InputFile byBytes = new InputFile(
                    new ByteArrayInputStream(decoded.bytes()), "product." + decoded.extension());
            return new CacheablePhoto(chatId, byBytes, caption, markup, product.getId());
        }
        InputFile byUrl = new InputFile().setMedia(product.getImageUrl());
        return new CacheablePhoto(chatId, byUrl, caption, markup, product.getId());
    }
}
