package com.example.productmanagement.service;

import com.example.productmanagement.dto.ProductDTO;
import com.example.productmanagement.entity.Product;
import com.example.productmanagement.exception.InvalidProductException;
import com.example.productmanagement.exception.ResourceNotFoundException;
import com.example.productmanagement.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    @Value("${app.low-stock-threshold:10}")
    private int lowStockThreshold;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public ProductDTO addProduct(ProductDTO dto) {
        validate(dto);
        Product product = new Product();
        copyToEntity(dto, product);
        return toDTO(repository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts(boolean sortByQuantity) {
        Sort sort = sortByQuantity
                ? Sort.by(Sort.Direction.ASC, "quantity")
                : Sort.by(Sort.Direction.ASC, "productId");
        return repository.findAll(sort).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Integer productId) {
        return toDTO(findOrThrow(productId));
    }

    @Override
    public ProductDTO updateProduct(Integer productId, ProductDTO dto) {
        validate(dto);
        Product existing = findOrThrow(productId);
        copyToEntity(dto, existing);
        return toDTO(repository.save(existing));
    }

    @Override
    public void deleteProduct(Integer productId) {
        repository.delete(findOrThrow(productId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByMinPrice(BigDecimal minPrice) {
        if (minPrice == null || minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException("minPrice must be 0.00 or more");
        }
        return repository.findByPriceGreaterThanEqual(minPrice).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new InvalidProductException("category is required");
        }
        return repository.findByCategoryIgnoreCase(category.trim()).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getTopStockProducts(int limit) {
        if (limit <= 0) {
            throw new InvalidProductException("limit must be greater than 0");
        }
        return repository.findTopNByOrderByQuantityDesc(PageRequest.of(0, limit)).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ helpers

    private Product findOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    /** Business validations: Price > 0.00 and Quantity >= 0 */
    private void validate(ProductDTO dto) {
        if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException("Price must be greater than 0.00");
        }
        if (dto.getQuantity() == null || dto.getQuantity() < 0) {
            throw new InvalidProductException("Quantity must be 0 or more");
        }
    }

    private void copyToEntity(ProductDTO dto, Product p) {
        p.setProductName(dto.getProductName().trim());
        p.setCategory(dto.getCategory().trim());
        p.setPrice(dto.getPrice());
        p.setQuantity(dto.getQuantity());
    }

    /** Low-stock calculation: quantity below threshold */
    private ProductDTO toDTO(Product p) {
        boolean low = p.getQuantity() != null && p.getQuantity() < lowStockThreshold;
        return new ProductDTO(p.getProductId(), p.getProductName(), p.getCategory(),
                p.getPrice(), p.getQuantity(), low);
    }
}
