package servelesspoc.product.service;

import jakarta.inject.Singleton;
import servelesspoc.product.dto.CreateProductRequestDto;
import servelesspoc.product.dto.ProductResponseDto;
import servelesspoc.product.dto.UpdateProductRequestDto;
import servelesspoc.product.exception.ProductException;
import servelesspoc.product.model.Product;
import servelesspoc.product.repository.ProductRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Singleton
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponseDto createProduct(CreateProductRequestDto dto) {
        String productId = UUID.randomUUID().toString();

        Product product = new Product(
                productId,
                dto.getName(),
                dto.getDescription(),
                dto.getPrice(),
                dto.getCategory(),
                dto.getStock()
        );

        Product savedProduct = productRepository.save(product);
        return convertToDto(savedProduct);
    }

    public ProductResponseDto getProduct(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductException("Produto não encontrado", 404));

        return convertToDto(product);
    }

    public List<ProductResponseDto> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ProductResponseDto updateProduct(String id, UpdateProductRequestDto dto) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductException("Produto não encontrado", 404));

        if (dto.getName() != null) {
            existingProduct.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            existingProduct.setDescription(dto.getDescription());
        }
        if (dto.getPrice() != null) {
            existingProduct.setPrice(dto.getPrice());
        }
        if (dto.getCategory() != null) {
            existingProduct.setCategory(dto.getCategory());
        }
        if (dto.getStock() != null) {
            existingProduct.setStock(dto.getStock());
        }

        existingProduct.setUpdatedAt(Instant.now());

        Product updatedProduct = productRepository.update(existingProduct);
        return convertToDto(updatedProduct);
    }

    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new ProductException("Produto não encontrado", 404);
        }
        productRepository.delete(id);
    }

    private ProductResponseDto convertToDto(Product product) {
        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getStock(),
                product.getCreatedAt() != null ? product.getCreatedAt().toString() : null,
                product.getUpdatedAt() != null ? product.getUpdatedAt().toString() : null
        );
    }
}
