package com.theara.shop.constant;

public enum OrderStatus {
    PENDING,     // placed from the bot, awaiting shop confirmation
    CONFIRMED,   // shop accepted the order
    PAID,        // payment received (reserved for payment integration)
    FULFILLED,   // delivered / completed
    CANCELLED
}
