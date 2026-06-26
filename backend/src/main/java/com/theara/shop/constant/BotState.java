package com.theara.shop.constant;

/**
 * Finite-state machine for multi-step bot conversations (checkout).
 * Telegram updates are stateless, so the current step is persisted per chat
 * in {@code bot_sessions} and consulted by the dispatcher before routing text.
 */
public enum BotState {
    IDLE,
    AWAITING_ADDRESS,
    AWAITING_PHONE,
    CONFIRMING,
    // admin: waiting for the admin to send a photo for a chosen product
    AWAITING_PRODUCT_IMAGE
}
