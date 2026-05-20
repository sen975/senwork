package com.campustrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campustrade.dto.PurchaseRequestDTO;
import com.campustrade.entity.PurchaseRequest;

public interface PurchaseRequestService extends IService<PurchaseRequest> {
    
    PurchaseRequest publishRequest(Long userId, PurchaseRequestDTO dto);
    
    PurchaseRequest updateRequest(Long userId, Long requestId, PurchaseRequestDTO dto);
    
    void deleteRequest(Long userId, Long requestId);
    
    void closeRequest(Long userId, Long requestId);
    
    PurchaseRequest getRequestDetail(Long requestId);
    
    Page<PurchaseRequest> getRequestPage(Integer page, Integer size, String keyword, String category, String sortBy);

    Page<PurchaseRequest> getMyRequestPage(Long userId, Integer page, Integer size, String status);
    
    void incrementViewCount(Long requestId);
}
