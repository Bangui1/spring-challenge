package com.benja.springchallenge.service;

import com.benja.springchallenge.dto.PageableResponseDTO;
import com.benja.springchallenge.dto.ProductRequestDTO;
import com.benja.springchallenge.dto.ProductResponseDTO;
import com.benja.springchallenge.exception.ProductAlreadyExistsException;
import com.benja.springchallenge.exception.ProductNotFoundException;
import com.benja.springchallenge.model.Product;
import com.benja.springchallenge.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        if (productRepository.existsByName(request.getName())) {
            throw new ProductAlreadyExistsException("Product with name: " + request.getName() + " already exists");
        }
        
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        
        Product savedProduct = productRepository.save(product);
        return convertToResponseDTO(savedProduct);
    }
    
    @Transactional
    public ProductResponseDTO updateProduct(UUID id, ProductRequestDTO request) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        
        if (productRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new ProductAlreadyExistsException("Product with name: " + request.getName() + " already exists");
        }
        
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setQuantity(request.getQuantity());
        
        Product updatedProduct = productRepository.save(existingProduct);
        return convertToResponseDTO(updatedProduct);
    }
    
    public ProductResponseDTO getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        return convertToResponseDTO(product);
    }
    
    public ProductResponseDTO getProductByName(String name) {
        Product product = productRepository.findByName(name)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with name: " + name));
        return convertToResponseDTO(product);
    }
    
    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
    
    public PageableResponseDTO<ProductResponseDTO> getProductsWithFilters(
            String name,
            String sortBy,
            String sortDirection,
            int page,
            int size) {
        
        Specification<Product> spec = Specification.where(null);
        
        if (name != null && !name.trim().isEmpty()) {
            spec = spec.and((root, query, criteriaBuilder) -> 
                criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), 
                    "%" + name.toLowerCase() + "%"));
        }

        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            
            switch (sortBy.toLowerCase()) {
                case "name":
                case "price":
                case "quantity":
                case "description":
                    sort = Sort.by(direction, sortBy);
                    break;
                default:
                    sort = Sort.by(Sort.Direction.ASC, "name");
            }
        }
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        
        return convertToPageableResponse(productPage);
    }
    
    private ProductResponseDTO convertToResponseDTO(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity()
        );
    }
    
    private PageableResponseDTO<ProductResponseDTO> convertToPageableResponse(Page<Product> productPage) {
        List<ProductResponseDTO> content = productPage.getContent()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        
        return new PageableResponseDTO<>(
                content,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements()
        );
    }
}
