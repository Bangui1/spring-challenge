package com.benja.springchallenge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDTO {
    
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private int quantity;
}
