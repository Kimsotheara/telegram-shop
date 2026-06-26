package com.theara.shop.telegram;

/**
 * Downloads a file (e.g. a photo an admin sent) from Telegram by its file_id.
 * Implemented by {@link ShopBot}, which holds the bot token needed to fetch it.
 * Handlers depend on this interface (via ObjectProvider) so they stay testable
 * and the app still boots when the bot isn't configured.
 */
public interface FileDownloader {
    Downloaded download(String fileId);

    record Downloaded(byte[] bytes, String contentType) {
    }
}
