package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.Product;
import com.infinitevision.infinite_store.dto.ApiResponse;
import com.infinitevision.infinite_store.dto.ProductCardDTO;
import com.infinitevision.infinite_store.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<ProductCardDTO> getAllProductCards() {

        List<Product> products = productRepository.findAll();
        log.info("Fetched {} products from repository", products.size());

        List<ProductCardDTO> productCards = products.stream()
                .map(p -> new ProductCardDTO(
                        null,
                        p.getId(),
                        p.getProductName(),
                        p.getMrp(),
                        p.getPrice(),
                        p.getThumbnailUrl(),
                        p.getRating(),
                        p.getUnitType(),
                        p.getDiscountPercentage(),
                        p.getTotalReviews()
                ))
                .toList();

        log.info("Converted products to ProductCardDTO list, size={}", productCards.size());
        return productCards;
    }

    public ApiResponse<List<Product>> getProductsByCategoryName(String categoryName) {

        log.info("Fetching products for categoryName: {}", categoryName);

        List<Product> products =
                productRepository.findByCategoryNameIgnoreCase(categoryName);

        if (products.isEmpty()) {
            log.warn("No products found for categoryName: {}", categoryName);

            return ApiResponse.failure(
                    "No products found for category: " + categoryName,
                    404
            );
        }

        log.info("Found {} products for categoryName: {}", products.size(), categoryName);

        return ApiResponse.success(
                "Products fetched successfully for category: " + categoryName,
                products
        );
    }
}
