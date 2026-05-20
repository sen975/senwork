package com.campustrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.dto.ProductDTO;
import com.campustrade.entity.Product;

import java.util.List;

public interface ProductService extends IService<Product> {

    Product publishProduct(Long userId, ProductDTO dto);

    Product updateProduct(Long userId, Long productId, ProductDTO dto);

    void deleteProduct(Long userId, Long productId);

    void offShelfProduct(Long userId, Long productId);

    void onShelfProduct(Long userId, Long productId);

    Product approveProduct(Long adminUserId, Long productId, String auditComment);

    Product rejectProduct(Long adminUserId, Long productId, String auditComment);

    Product aiReviewProduct(Long productId);

    Product getProductDetail(Long productId, Long currentUserId);

    Page<Product> getMyProductPage(Long userId, Integer page, Integer size, String status);

    Page<Product> getMyWantedProductPage(Long userId, Integer page, Integer size);

    Page<Product> getProductPage(Integer page, Integer size, String keyword, String category,
                                  String conditionLevel, String sortBy);

    List<Product> listAiReferenceProducts(String keyword, String category, String conditionLevel, Integer limit);

    Page<Product> getAdminProductPage(Integer page, Integer size, String auditStatus, String keyword);

    void wantProduct(Long userId, Long productId);

    void unWantProduct(Long userId, Long productId);

    void incrementViewCount(Long productId);
}
