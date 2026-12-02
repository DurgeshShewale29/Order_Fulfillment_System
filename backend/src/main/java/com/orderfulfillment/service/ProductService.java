package com.orderfulfillment.service;

import com.orderfulfillment.dto.ProductDto;
import com.orderfulfillment.entity.Category;
import com.orderfulfillment.entity.Product;
import com.orderfulfillment.exception.DuplicateResourceException;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.CategoryRepository;
import com.orderfulfillment.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public Page<ProductDto> getProducts(String name, Long categoryId, Boolean active, Pageable pageable) {
        String pattern = (name == null || name.isBlank())
                ? "%"
                : "%" + name.trim().toLowerCase() + "%";
        return productRepository.search(pattern, categoryId, active, pageable).map(this::mapToDto);
    }

    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return mapToDto(product);
    }

    public ProductDto createProduct(ProductDto dto) {
        if (productRepository.existsBySku(dto.getSku())) {
            throw new DuplicateResourceException("A product with SKU " + dto.getSku() + " already exists");
        }
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = Product.builder()
                .sku(dto.getSku())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .category(category)
                .active(dto.isActive())
                .build();
                
        return mapToDto(productRepository.save(product));
    }

    public ProductDto updateProduct(Long id, ProductDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
                
        if (productRepository.existsBySkuAndIdNot(dto.getSku(), id)) {
            throw new DuplicateResourceException("A product with SKU " + dto.getSku() + " already exists");
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setSku(dto.getSku());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(category);
        product.setActive(dto.isActive());
        
        return mapToDto(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setActive(false); // soft delete
        productRepository.save(product);
    }

    private ProductDto mapToDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setSku(product.getSku());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setActive(product.isActive());
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
        return dto;
    }
}
