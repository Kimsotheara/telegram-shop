package com.theara.shop.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@ConfigurationProperties(prefix = "bot")
public class BotProperties {
    private boolean enabled = true;
    /** long-polling | webhook */
    private String mode = "long-polling";
    private String username;
    private String token;
    /** Telegram user ids allowed to run admin commands. */
    private List<Long> adminIds = List.of();
    private String currency = "$";
    private String shopName = "Shop";
    private int pageSize = 6;
    private Webhook webhook = new Webhook();

    public boolean isAdmin(Long telegramId) {
        return telegramId != null && adminIds.contains(telegramId);
    }

    public Set<Long> adminIdSet() {
        return new HashSet<>(adminIds);
    }

    @Getter
    @Setter
    public static class Webhook {
        private String url;
        private String secret;
    }
}
