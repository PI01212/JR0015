package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.CarProduct.AddProductDTO;
import com.system.dto.CarProduct.ProductFilterDTO;
import com.system.dto.CarProduct.ProductListDTO;
import com.system.dto.CarProduct.UpdateProductDTO;
import com.system.entity.Article;
import com.system.entity.CarProduct;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CarProductMapper;
import com.system.service.CarProductService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.CarProduct.ProductVO;
import com.system.vo.PageVo;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CarProductServiceImpl extends ServiceImpl<CarProductMapper,CarProduct> implements CarProductService {
    @Override
    public ResponseResult getProductList(ProductListDTO productListDTO) {
        Integer currentPage = productListDTO.getPageNum() != null ? productListDTO.getPageNum() : 1;
        Integer pageSize = productListDTO.getPageSize() != null ? productListDTO.getPageSize() : 10;


        ProductFilterDTO filter = productListDTO.getFilterForm();
        Page<CarProduct> page = new Page<>(currentPage, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<CarProduct> queryWrapper = new LambdaQueryWrapper<>();

        if (filter.getBrand() != null && !filter.getBrand().trim().isEmpty()) {
            queryWrapper.like(CarProduct::getBrand, filter.getBrand().trim());
        }
        if (filter.getModel() != null && !filter.getModel().trim().isEmpty()) {
            queryWrapper.like(CarProduct::getModel, filter.getModel().trim());
        }
        if (filter.getStatus() != null) {
            queryWrapper.eq(CarProduct::getStatus, filter.getStatus());
        }

        queryWrapper.orderByAsc(CarProduct::getId);

        // 执行分页查询
        page(page, queryWrapper);

        // 获取数据
        List<CarProduct> List = page.getRecords();

        // 封装VO
        List<ProductVO> userVoList = BeanCopyUtils.copyBeanList(List, ProductVO.class);

        // 返回结果
        PageVo pageVo = new PageVo(userVoList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addProduct(AddProductDTO addProductDTO) {
        CarProduct newProduct = BeanCopyUtils.copyBean(addProductDTO, CarProduct.class);
        Date now = new Date();
        newProduct.setCostomId(addProductDTO.getCostomId());
        newProduct.setCreateTime(now);
        newProduct.setUpdateTime(now);
        newProduct.setStatus(1);
        save(newProduct);

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult updateProduct(UpdateProductDTO updateProductDTO) {
        CarProduct newProduct = BeanCopyUtils.copyBean(updateProductDTO, CarProduct.class);
        Date now = new Date();
        updateById(newProduct);
        newProduct.setUpdateTime(now);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult deleteProduct(Long id) {
        try {
            // 参数校验
            if (id == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "车辆ID不能为空");
            }

            // 检查商品是否存在
            CarProduct existingProduct = this.getById(id);
            if (existingProduct == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "车辆不存在");
            }

            // 检查商品是否处于上架状态，上架商品不能删除
            if (existingProduct.getStatus()==1) {
                return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED,
                        String.format("品牌:【%s】，车辆：【%s】处于上架状态，无法删除。请先将文章下架再删除。", existingProduct.getBrand(),existingProduct.getModel()));
            }

            // 删除商品
            boolean deleteResult = this.removeById(id);
            if (!deleteResult) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "车辆删除失败");
            }

            return ResponseResult.okResult("车辆删除成功");

        } catch (Exception e) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "系统异常，删除车辆失败");
        }
    }
}
