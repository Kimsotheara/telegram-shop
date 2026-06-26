package com.theara.shop.entity;

import com.theara.shop.constant.Audit;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SQLRestriction("is_deleted = 0")
@Entity
@Table(name = "products")
public class Product extends Audit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Optional external image URL (alternative to an uploaded image). */
    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    /**
     * Uploaded image stored inline as a base64 data URL ("data:image/png;base64,...").
     * Kept in the DB (no filesystem dependency), mirroring the ERP's image approach.
     */
    @Column(name = "image", columnDefinition = "TEXT")
    private String image;

    /**
     * Cached Telegram file_id returned the first time we send this product's photo.
     * Reusing it makes later sends instant (no re-upload). Cleared when the image changes.
     */
    @Column(name = "telegram_file_id", length = 200)
    private String telegramFileId;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "stock_qty", nullable = false)
    private Integer stockQty = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
