package com.theara.shop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * De-duplication ledger. Telegram redelivers updates (especially over webhooks),
 * so we record each update_id and skip ones we've already handled — this prevents
 * a retried "add to cart" or "confirm order" from being applied twice.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "processed_updates")
public class ProcessedUpdate {
    @Id
    @Column(name = "update_id")
    private Long updateId;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;
}
