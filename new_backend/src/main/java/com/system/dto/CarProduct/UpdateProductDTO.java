package com.system.dto.CarProduct;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateProductDTO {
    private Long id;
    private String brand;
    private String model;
    private BigDecimal price;
    private Integer year;
    private String color;
    private Integer stockQuantity;
    private String imageUrl;
    private Integer status;

}
