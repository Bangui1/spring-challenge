package com.benja.springchallenge.service;

import com.benja.springchallenge.dto.ProductRequestDTO;
import com.benja.springchallenge.dto.ProductResponseDTO;
import com.benja.springchallenge.exception.ProductAlreadyExistsException;
import com.benja.springchallenge.exception.ProductNotFoundException;
import com.benja.springchallenge.model.Product;
import com.benja.springchallenge.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductRequestDTO productRequestDTO;
    private Product product;
    private UUID productId;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        
        productRequestDTO = new ProductRequestDTO();
        productRequestDTO.setName("Test Product");
        productRequestDTO.setDescription("Test Description");
        productRequestDTO.setPrice(new BigDecimal("29.99"));
        productRequestDTO.setQuantity(100);

        product = new Product();
        product.setId(productId);
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("29.99"));
        product.setQuantity(100);
    }

    @Test
    void createProduct_Success() {
        when(productRepository.existsByName("Test Product")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponseDTO result = productService.createProduct(productRequestDTO);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals("Test Description", result.getDescription());
        assertEquals(new BigDecimal("29.99"), result.getPrice());
        assertEquals(100, result.getQuantity());
        
        verify(productRepository).existsByName("Test Product");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_ThrowsException_WhenProductNameExists() {
        when(productRepository.existsByName("Test Product")).thenReturn(true);

        ProductAlreadyExistsException exception = assertThrows(
            ProductAlreadyExistsException.class,
            () -> productService.createProduct(productRequestDTO)
        );
        
        assertEquals("Product with name: Test Product already exists", exception.getMessage());
        verify(productRepository).existsByName("Test Product");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_Success() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.existsByNameAndIdNot("Test Product", productId)).thenReturn(false);
        when(productRepository.save(product)).thenReturn(product);

        ProductResponseDTO result = productService.updateProduct(productId, productRequestDTO);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository).findById(productId);
        verify(productRepository).existsByNameAndIdNot("Test Product", productId);
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_ThrowsException_WhenProductNotFound() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(
            ProductNotFoundException.class,
            () -> productService.updateProduct(productId, productRequestDTO)
        );
        
        assertEquals("Product not found with id: " + productId, exception.getMessage());
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_ThrowsException_WhenNameAlreadyExists() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.existsByNameAndIdNot("Test Product", productId)).thenReturn(true);

        ProductAlreadyExistsException exception = assertThrows(
            ProductAlreadyExistsException.class,
            () -> productService.updateProduct(productId, productRequestDTO)
        );
        
        assertEquals("Product with name: Test Product already exists", exception.getMessage());
        verify(productRepository).findById(productId);
        verify(productRepository).existsByNameAndIdNot("Test Product", productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductById_Success() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        ProductResponseDTO result = productService.getProductById(productId);

        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("Test Product", result.getName());
        verify(productRepository).findById(productId);
    }

    @Test
    void getProductById_ThrowsException_WhenProductNotFound() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(
            ProductNotFoundException.class,
            () -> productService.getProductById(productId)
        );
        
        assertEquals("Product not found with id: " + productId, exception.getMessage());
        verify(productRepository).findById(productId);
    }

    @Test
    void getProductByName_Success() {
        when(productRepository.findByName("Test Product")).thenReturn(Optional.of(product));

        ProductResponseDTO result = productService.getProductByName("Test Product");

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository).findByName("Test Product");
    }

    @Test
    void getProductByName_ThrowsException_WhenProductNotFound() {
        when(productRepository.findByName("Test Product")).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(
            ProductNotFoundException.class,
            () -> productService.getProductByName("Test Product")
        );
        
        assertEquals("Product not found with name: Test Product", exception.getMessage());
        verify(productRepository).findByName("Test Product");
    }

    @Test
    void deleteProduct_Success() {
        when(productRepository.existsById(productId)).thenReturn(true);

        productService.deleteProduct(productId);

        verify(productRepository).existsById(productId);
        verify(productRepository).deleteById(productId);
    }

    @Test
    void deleteProduct_ThrowsException_WhenProductNotFound() {
        when(productRepository.existsById(productId)).thenReturn(false);

        ProductNotFoundException exception = assertThrows(
            ProductNotFoundException.class,
            () -> productService.deleteProduct(productId)
        );
        
        assertEquals("Product not found with id: " + productId, exception.getMessage());
        verify(productRepository).existsById(productId);
        verify(productRepository, never()).deleteById(any(UUID.class));
    }
}
