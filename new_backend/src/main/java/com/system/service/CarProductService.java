package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.CarProduct.AddProductDTO;
import com.system.dto.CarProduct.ProductListDTO;
import com.system.dto.CarProduct.UpdateProductDTO;
import com.system.entity.CarProduct;
import com.system.entity.ResponseResult;

public interface CarProductService extends IService<CarProduct> {
    ResponseResult getProductList(ProductListDTO productListDTO);

    ResponseResult addProduct(AddProductDTO addProductDTO);

    ResponseResult updateProduct(UpdateProductDTO updateProductDTO);

    ResponseResult deleteProduct(Long id);
}
