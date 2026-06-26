package com.theara.shop.telegram;

import lombok.experimental.UtilityClass;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

/** Factory helpers for the outbound Telegram methods used across handlers. */
@UtilityClass
public class BotReplies {

    public SendMessage send(Long chatId, String text, InlineKeyboardMarkup markup) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .parseMode("HTML")
                .replyMarkup(markup)
                .build();
    }

    public SendMessage send(Long chatId, String text) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .parseMode("HTML")
                .build();
    }

    public EditMessageText edit(Long chatId, Integer messageId, String text, InlineKeyboardMarkup markup) {
        return EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(text)
                .parseMode("HTML")
                .replyMarkup(markup)
                .build();
    }

    public DeleteMessage delete(Long chatId, Integer messageId) {
        return DeleteMessage.builder().chatId(chatId.toString()).messageId(messageId).build();
    }

    public AnswerCallbackQuery answer(String callbackQueryId) {
        return AnswerCallbackQuery.builder().callbackQueryId(callbackQueryId).build();
    }

    public AnswerCallbackQuery answer(String callbackQueryId, String text, boolean alert) {
        return AnswerCallbackQuery.builder()
                .callbackQueryId(callbackQueryId)
                .text(text)
                .showAlert(alert)
                .build();
    }
}
