package com.theara.shop.service;

import com.theara.shop.dto.request.ProductRequest;
import com.theara.shop.dto.response.ProductResponse;
import com.theara.shop.entity.Product;
import com.theara.shop.service.ImageCodec.Image;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Long id, ProductRequest request);
    ProductResponse getProductById(Long id);
    Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable);
    void deleteProduct(Long id);

    /** Store an uploaded image (base64 in the DB), replacing any existing one. */
    ProductResponse setImage(Long id, MultipartFile file);
    /** Store raw image bytes (e.g. a photo downloaded from Telegram) as base64. */
    ProductResponse setImage(Long id, String contentType, byte[] bytes);
    /** Decode the product's stored image to bytes + content type, or 404 if it has none. */
    Image loadImage(Long id);
    void removeImage(Long id);
    /** Remember the Telegram file_id after the bot first sends this product's photo. */
    void cacheTelegramFileId(Long id, String fileId);

    /** Entity-level access for bot rendering. */
    Page<Product> pageByCategory(Long categoryId, int page, int size);
    Product requireById(Long id);
}
