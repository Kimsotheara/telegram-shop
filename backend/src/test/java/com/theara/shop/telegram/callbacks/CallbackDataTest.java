package com.theara.shop.telegram.callbacks;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CallbackDataTest {

    @Test
    void encodesAndParsesRoundTrip() {
        CallbackData original = CallbackData.of(CallbackAction.CAT, 7L, 2L);
        String wire = original.encode();

        assertThat(wire).isEqualTo("CAT:7:2");
        assertThat(wire.getBytes()).hasSizeLessThan(64); // Telegram callback_data limit

        CallbackData parsed = CallbackData.parse(wire);
        assertThat(parsed.action()).isEqualTo(CallbackAction.CAT);
        assertThat(parsed.arg0()).isEqualTo(7L);
        assertThat(parsed.arg1()).isEqualTo(2L);
    }

    @Test
    void encodesActionOnly() {
        assertThat(CallbackData.of(CallbackAction.CART).encode()).isEqualTo("CART");
        assertThat(CallbackData.of(CallbackAction.ADD, 42L).encode()).isEqualTo("ADD:42");
    }

    @Test
    void parsesUnknownOrEmptyAsNoop() {
        assertThat(CallbackData.parse(null).action()).isEqualTo(CallbackAction.NOOP);
        assertThat(CallbackData.parse("").action()).isEqualTo(CallbackAction.NOOP);
        assertThat(CallbackData.parse("BOGUS:1").action()).isEqualTo(CallbackAction.NOOP);
    }

    @Test
    void parseToleratesNonNumericArgs() {
        CallbackData parsed = CallbackData.parse("PROD:abc");
        assertThat(parsed.action()).isEqualTo(CallbackAction.PROD);
        assertThat(parsed.arg0()).isNull();
    }
}
