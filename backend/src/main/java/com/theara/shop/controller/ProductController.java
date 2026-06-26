package com.theara.shop.controller;

import com.theara.shop.constant.ErrorCode;
import com.theara.shop.dto.request.ProductRequest;
import com.theara.shop.dto.response.DefaultResponse;
import com.theara.shop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.theara.shop.service.ImageCodec;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
@Tag(name = "Product", description = "Shop product catalog")
public class ProductController {
    private final ProductService productService;

    @Operation(summary = "List products in a category (paged)")
    @GetMapping
    public ResponseEntity<?> getProducts(@RequestParam Long categoryId,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        return DefaultResponse.withCode(
                productService.getProductsByCategory(categoryId, PageRequest.of(page, size)),
                ErrorCode.SUCCESS);
    }

    @Operation(summary = "Get product by id")
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        return DefaultResponse.withCode(productService.getProductById(id), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Create product")
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductRequest request) {
        return DefaultResponse.withCode(productService.createProduct(request), ErrorCode.CREATED);
    }

    @Operation(summary = "Update product")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return DefaultResponse.withCode(productService.updateProduct(id, request), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Delete product", description = "Soft-deletes a product.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return DefaultResponse.withCode(null, ErrorCode.SUCCESS);
    }

    @Operation(summary = "Upload product image",
            description = "Multipart upload (field name 'file'). Replaces any existing image.")
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return DefaultResponse.withCode(productService.setImage(id, file), ErrorCode.SUCCESS);
    }

    @Operation(summary = "Download product image", description = "Decodes the stored base64 image.")
    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> getImage(@PathVariable Long id) {
        ImageCodec.Image image = productService.loadImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .body(new ByteArrayResource(image.bytes()));
    }

    @Operation(summary = "Delete product image")
    @DeleteMapping("/{id}/image")
    public ResponseEntity<?> deleteImage(@PathVariable Long id) {
        productService.removeImage(id);
        return DefaultResponse.withCode(null, ErrorCode.SUCCESS);
    }
}
