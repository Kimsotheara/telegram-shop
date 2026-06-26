package com.theara.shop.telegram;

import lombok.Getter;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

/**
 * A {@link SendPhoto} that remembers which product it depicts. When the bot sends
 * one built from a disk file (or URL), Telegram returns a reusable {@code file_id};
 * {@code productId} tells {@link ShopBot} which product to cache it on. If the photo
 * was already sent from a cached file_id, {@code productId} is left null (no re-cache).
 */
@Getter
public class CacheablePhoto extends SendPhoto {
    private final Long productId;

    public CacheablePhoto(Long chatId, InputFile photo, String caption,
                          InlineKeyboardMarkup markup, Long productId) {
        setChatId(chatId.toString());
        setPhoto(photo);
        if (caption != null) {
            setCaption(caption);
            setParseMode("HTML");
        }
        setReplyMarkup(markup);
        this.productId = productId;
    }
}
