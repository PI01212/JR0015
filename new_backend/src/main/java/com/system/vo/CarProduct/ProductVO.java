package com.system.vo.CarProduct;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductVO {
    private Long id;
    private String brand;
    private String model;
    private BigDecimal price;
    private Integer year;
    private String color;
    private Integer stockQuantity;
    private Long costomId;
    private String costomName;
    private String Avatar;
    private String imageUrl;
    private Integer status;
}
