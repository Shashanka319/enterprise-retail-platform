package com.retail.catalogservice.service;

import com.retail.catalogservice.dto.ProductRequest;
import com.retail.catalogservice.entity.Product;
import com.retail.catalogservice.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(ProductRequest request) {
        String cleanSku = request.getSku().trim();
        if (productRepository.findBySkuIgnoreCase(cleanSku).isPresent()) {
            throw new RuntimeException("Product with SKU already exists: " + cleanSku);
        }
        Product product = new Product(
                cleanSku,
                request.getName().trim(),
                request.getCategory().trim(),
                request.getPrice(),
                request.getStockQuantity()
        );
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category.trim());
    }

    public Product updateProduct(Long id, ProductRequest request) {
        Product existing = getProductById(id);
        existing.setSku(request.getSku().trim());
        existing.setName(request.getName().trim());
        existing.setCategory(request.getCategory().trim());
        existing.setPrice(request.getPrice());
        existing.setStockQuantity(request.getStockQuantity());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        productRepository.delete(existing);
    }
}