package com.theara.shop.service;

import com.theara.shop.entity.Customer;

public interface CustomerService {
    /** Find-or-create the shopper for a Telegram user, refreshing their profile fields. */
    Customer upsert(Long telegramId, String firstName, String lastName, String username);
    Customer requireByTelegramId(Long telegramId);
}
