package com.theara.shop.telegram.callbacks;

/**
 * Compact, colon-delimited callback payload: {@code ACTION:arg0:arg1}.
 * Stays well under Telegram's 64-byte limit and avoids JSON parsing in handlers.
 */
public record CallbackData(CallbackAction action, Long arg0, Long arg1) {

    private static final String SEP = ":";

    public static CallbackData of(CallbackAction action) {
        return new CallbackData(action, null, null);
    }

    public static CallbackData of(CallbackAction action, Long arg0) {
        return new CallbackData(action, arg0, null);
    }

    public static CallbackData of(CallbackAction action, Long arg0, Long arg1) {
        return new CallbackData(action, arg0, arg1);
    }

    /** Encode to the wire form stored in a button's callback_data. */
    public String encode() {
        StringBuilder sb = new StringBuilder(action.name());
        if (arg0 != null) sb.append(SEP).append(arg0);
        if (arg1 != null) sb.append(SEP).append(arg1);
        return sb.toString();
    }

    /** Parse wire form back into a CallbackData; unknown/empty input becomes NOOP. */
    public static CallbackData parse(String raw) {
        if (raw == null || raw.isBlank()) return of(CallbackAction.NOOP);
        String[] parts = raw.split(SEP);
        CallbackAction action;
        try {
            action = CallbackAction.valueOf(parts[0]);
        } catch (IllegalArgumentException ex) {
            return of(CallbackAction.NOOP);
        }
        Long a0 = parts.length > 1 ? parseLong(parts[1]) : null;
        Long a1 = parts.length > 2 ? parseLong(parts[2]) : null;
        return new CallbackData(action, a0, a1);
    }

    private static Long parseLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
