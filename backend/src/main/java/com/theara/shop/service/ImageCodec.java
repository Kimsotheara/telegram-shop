package com.theara.shop.service;

import com.theara.shop.exception.ApiException;
import lombok.experimental.UtilityClass;

import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Encodes/decodes product images as base64 <em>data URLs</em>
 * ("data:image/png;base64,AAAA...") so the bytes live inline in the DB column.
 */
@UtilityClass
public class ImageCodec {

    private final Map<String, String> ALLOWED = Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/webp", "webp",
            "image/gif", "gif");

    private final Pattern DATA_URL = Pattern.compile("^data:(?<mime>[^;,]+);base64,(?<data>.+)$", Pattern.DOTALL);

    /** Decoded image: its MIME type, file extension, and raw bytes. */
    public record Image(String contentType, String extension, byte[] bytes) {
    }

    /** Build a data URL from a content type + raw bytes (validates the type). */
    public String toDataUrl(String contentType, byte[] bytes) {
        if (contentType == null || !ALLOWED.containsKey(contentType.toLowerCase())) {
            throw ApiException.badRequest("Unsupported image type. Use PNG, JPEG, WEBP or GIF.");
        }
        return "data:" + contentType.toLowerCase() + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }

    /** Parse a stored data URL back into its MIME type and bytes. */
    public Image decode(String dataUrl) {
        if (dataUrl == null) {
            throw ApiException.notFound("Image");
        }
        Matcher m = DATA_URL.matcher(dataUrl.trim());
        if (!m.matches()) {
            throw ApiException.badRequest("Image must be a base64 data URL");
        }
        String mime = m.group("mime").toLowerCase();
        String ext = ALLOWED.get(mime);
        if (ext == null) {
            throw ApiException.badRequest("Unsupported image type. Use PNG, JPEG, WEBP or GIF.");
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(m.group("data"));
            return new Image(mime, ext, bytes);
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Image is not valid base64");
        }
    }
}
