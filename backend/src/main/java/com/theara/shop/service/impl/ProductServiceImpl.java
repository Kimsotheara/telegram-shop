package com.theara.shop.service.impl;

import com.theara.shop.dto.request.ProductRequest;
import com.theara.shop.dto.response.ProductResponse;
import com.theara.shop.entity.Category;
import com.theara.shop.entity.Product;
import com.theara.shop.exception.ApiException;
import com.theara.shop.mapper.ProductMapper;
import com.theara.shop.repository.ProductRepository;
import com.theara.shop.service.CategoryService;
import com.theara.shop.service.ImageCodec;
import com.theara.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = requireById(id);
        apply(product, request);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return productMapper.toResponse(requireById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndIsActiveTrue(categoryId, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = requireById(id);
        product.setIsDeleted(1);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductResponse setImage(Long id, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Image file is required");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read uploaded image", e);
        }
        return setImage(id, file.getContentType(), bytes);
    }

    @Override
    @Transactional
    public ProductResponse setImage(Long id, String contentType, byte[] bytes) {
        Product product = requireById(id);
        product.setImage(ImageCodec.toDataUrl(contentType, bytes));
        product.setTelegramFileId(null); // force the bot to re-cache for the new image
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ImageCodec.Image loadImage(Long id) {
        Product product = requireById(id);
        if (product.getImage() == null) {
            throw ApiException.notFound("Image");
        }
        return ImageCodec.decode(product.getImage());
    }

    @Override
    @Transactional
    public void removeImage(Long id) {
        Product product = requireById(id);
        if (product.getImage() != null) {
            product.setImage(null);
            product.setTelegramFileId(null);
            productRepository.save(product);
        }
    }

    @Override
    @Transactional
    public void cacheTelegramFileId(Long id, String fileId) {
        productRepository.findById(id).ifPresent(p -> {
            p.setTelegramFileId(fileId);
            productRepository.save(p);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> pageByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productRepository.findByCategoryIdAndIsActiveTrue(categoryId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Product requireById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> ApiException.notFound("Product"));
    }

    private void apply(Product p, ProductRequest r) {
        Category category = categoryService.requireById(r.getCategoryId());
        p.setCategory(category);
        p.setName(r.getName());
        p.setDescription(r.getDescription());
        p.setImageUrl(r.getImageUrl());
        p.setPrice(r.getPrice());
        if (r.getStockQty() != null) p.setStockQty(r.getStockQty());
        if (r.getIsActive() != null) p.setIsActive(r.getIsActive());
    }
}
