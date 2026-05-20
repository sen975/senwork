package com.campustrade.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.common.ErrorCode;
import com.campustrade.dto.PurchaseRequestDTO;
import com.campustrade.entity.PurchaseRequest;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.mapper.PurchaseRequestMapper;
import com.campustrade.service.FileStorageService;
import com.campustrade.service.PurchaseRequestService;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PurchaseRequestServiceImpl extends ServiceImpl<PurchaseRequestMapper, PurchaseRequest> implements PurchaseRequestService {

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public PurchaseRequest publishRequest(Long userId, PurchaseRequestDTO dto) {
        PurchaseRequest request = new PurchaseRequest();
        request.setUserId(userId);
        request.setTitle(dto.getTitle());
        request.setDescription(dto.getDescription());
        request.setBudgetMin(dto.getBudgetMin());
        request.setBudgetMax(dto.getBudgetMax());
        request.setCategory(dto.getCategory());
        request.setImages(dto.getImages());
        request.setTradeLocation(dto.getTradeLocation());
        request.setLatitude(dto.getLatitude());
        request.setLongitude(dto.getLongitude());
        request.setViewCount(0);
        request.setStatus("ACTIVE");
        
        this.save(request);
        return request;
    }

    @Override
    public PurchaseRequest updateRequest(Long userId, Long requestId, PurchaseRequestDTO dto) {
        PurchaseRequest request = this.getById(requestId);
        if (request == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "求购不存在");
        }
        if (!request.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权修改他人求购");
        }
        
        String previousImages = request.getImages();
        request.setTitle(dto.getTitle());
        request.setDescription(dto.getDescription());
        request.setBudgetMin(dto.getBudgetMin());
        request.setBudgetMax(dto.getBudgetMax());
        request.setCategory(dto.getCategory());
        request.setImages(dto.getImages());
        request.setTradeLocation(dto.getTradeLocation());
        request.setLatitude(dto.getLatitude());
        request.setLongitude(dto.getLongitude());
        
        this.updateById(request);
        cleanupRemovedImages(previousImages, request.getImages());
        return request;
    }

    @Override
    public void deleteRequest(Long userId, Long requestId) {
        PurchaseRequest request = this.getById(requestId);
        if (request == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "求购不存在");
        }
        if (!request.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权删除他人求购");
        }
        
        cleanupRemovedImages(request.getImages(), null);
        this.removeById(requestId);
    }

    @Override
    public void closeRequest(Long userId, Long requestId) {
        PurchaseRequest request = this.getById(requestId);
        if (request == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "求购不存在");
        }
        if (!request.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权操作他人求购");
        }
        
        request.setStatus("CLOSED");
        this.updateById(request);
    }

    @Override
    public PurchaseRequest getRequestDetail(Long requestId) {
        PurchaseRequest request = this.getById(requestId);
        if (request == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "求购不存在");
        }
        
        User user = userService.getUserById(request.getUserId());
        request.setUser(user);
        
        return request;
    }

    @Override
    public Page<PurchaseRequest> getRequestPage(Integer page, Integer size, String keyword, String category, String sortBy) {
        Page<PurchaseRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PurchaseRequest> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(PurchaseRequest::getStatus, "ACTIVE");
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(PurchaseRequest::getTitle, keyword)
                            .or()
                            .like(PurchaseRequest::getDescription, keyword));
        }
        
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(PurchaseRequest::getCategory, category);
        }
        
        if ("budget_asc".equals(sortBy)) {
            wrapper.orderByAsc(PurchaseRequest::getBudgetMin);
        } else if ("budget_desc".equals(sortBy)) {
            wrapper.orderByDesc(PurchaseRequest::getBudgetMax);
        } else {
            wrapper.orderByDesc(PurchaseRequest::getCreateTime);
        }
        
        Page<PurchaseRequest> result = this.page(pageParam, wrapper);
        
        result.getRecords().forEach(request -> {
            User user = userService.getUserById(request.getUserId());
            request.setUser(user);
        });
        
        return result;
    }

    @Override
    public Page<PurchaseRequest> getMyRequestPage(Long userId, Integer page, Integer size, String status) {
        Page<PurchaseRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PurchaseRequest> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(PurchaseRequest::getUserId, userId);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(PurchaseRequest::getStatus, status);
        }
        wrapper.orderByDesc(PurchaseRequest::getCreateTime);

        Page<PurchaseRequest> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(request -> {
            User user = userService.getUserById(request.getUserId());
            request.setUser(user);
        });
        return result;
    }

    @Override
    public void incrementViewCount(Long requestId) {
        PurchaseRequest request = this.getById(requestId);
        if (request != null) {
            request.setViewCount(request.getViewCount() + 1);
            this.updateById(request);
        }
    }

    private void cleanupRemovedImages(String previousImagesJson, String currentImagesJson) {
        Set<String> previousImages = parseImageSet(previousImagesJson);
        if (previousImages.isEmpty()) {
            return;
        }

        Set<String> currentImages = parseImageSet(currentImagesJson);
        previousImages.removeAll(currentImages);
        previousImages.forEach(fileStorageService::deleteFileByUrl);
    }

    private Set<String> parseImageSet(String imagesJson) {
        if (StrUtil.isBlank(imagesJson)) {
            return new HashSet<>();
        }

        try {
            String normalized = imagesJson.trim();
            if (normalized.startsWith("[") && normalized.endsWith("]")) {
                normalized = normalized.substring(1, normalized.length() - 1);
            }
            if (StrUtil.isBlank(normalized)) {
                return new HashSet<>();
            }

            return Arrays.stream(normalized.split(","))
                    .map(String::trim)
                    .map(value -> value.replaceAll("^\"|\"$", ""))
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toCollection(HashSet::new));
        } catch (Exception e) {
            return new HashSet<>();
        }
    }
}
