package com.example.productmanagement.controller;

import com.example.productmanagement.dto.ProductDTO;
import com.example.productmanagement.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ProductAdd
    @PostMapping
    public ResponseEntity<ProductDTO> addProduct(@Valid @RequestBody ProductDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addProduct(dto));
    }

    // ProductDisplay (optional ?sortByQuantity=true for quantity-based sorting)
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(
            @RequestParam(defaultValue = "false") boolean sortByQuantity) {
        return ResponseEntity.ok(service.getAllProducts(sortByQuantity));
    }

    // ProductGetById
    @GetMapping("/{productId}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Integer productId) {
        return ResponseEntity.ok(service.getProductById(productId));
    }

    // ProductUpdate
    @PutMapping("/{productId}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Integer productId,
                                                    @Valid @RequestBody ProductDTO dto) {
        return ResponseEntity.ok(service.updateProduct(productId, dto));
    }

    // ProductDelete
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer productId) {
        service.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    // Rep: Price
    @GetMapping("/reports/price")
    public ResponseEntity<List<ProductDTO>> reportByPrice(@RequestParam BigDecimal minPrice) {
        return ResponseEntity.ok(service.getProductsByMinPrice(minPrice));
    }

    // Rep: Category
    @GetMapping("/reports/category")
    public ResponseEntity<List<ProductDTO>> reportByCategory(@RequestParam String category) {
        return ResponseEntity.ok(service.getProductsByCategory(category));
    }

    // Rep: TopStock
    @GetMapping("/reports/top-stock")
    public ResponseEntity<List<ProductDTO>> reportTopStock(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(service.getTopStockProducts(limit));
    }
}
