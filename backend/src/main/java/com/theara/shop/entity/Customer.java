package com.theara.shop.entity;

import com.theara.shop.constant.Audit;
import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "customers", uniqueConstraints =
        @UniqueConstraint(name = "uk_customers_telegram_id", columnNames = "telegram_id"))
public class Customer extends Audit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Telegram user id — stable identity of the shopper. */
    @Column(name = "telegram_id", nullable = false)
    private Long telegramId;

    @Column(name = "first_name", length = 120)
    private String firstName;

    @Column(name = "last_name", length = 120)
    private String lastName;

    @Column(length = 120)
    private String username;

    @Column(length = 40)
    private String phone;
}
