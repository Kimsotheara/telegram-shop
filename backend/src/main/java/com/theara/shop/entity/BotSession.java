package com.theara.shop.entity;

import com.theara.shop.constant.Audit;
import com.theara.shop.constant.BotState;
import jakarta.persistence.*;
import lombok.*;

/**
 * Per-chat conversation state for multi-step flows (checkout). One row per chat.
 * Scratch fields hold partial input collected across messages.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "bot_sessions", uniqueConstraints =
        @UniqueConstraint(name = "uk_bot_sessions_chat_id", columnNames = "chat_id"))
public class BotSession extends Audit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BotState state = BotState.IDLE;

    @Column(name = "tmp_address", columnDefinition = "TEXT")
    private String tmpAddress;

    @Column(name = "tmp_phone", length = 40)
    private String tmpPhone;

    /** Target product while an admin is uploading an image (AWAITING_PRODUCT_IMAGE). */
    @Column(name = "tmp_product_id")
    private Long tmpProductId;

    public void reset() {
        this.state = BotState.IDLE;
        this.tmpAddress = null;
        this.tmpPhone = null;
        this.tmpProductId = null;
    }
}
