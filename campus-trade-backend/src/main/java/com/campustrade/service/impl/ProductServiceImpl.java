package com.campustrade.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campustrade.common.ErrorCode;
import com.campustrade.dto.AiProductAuditDecisionDTO;
import com.campustrade.dto.ProductDTO;
import com.campustrade.entity.Product;
import com.campustrade.entity.User;
import com.campustrade.entity.UserWant;
import com.campustrade.exception.BusinessException;
import com.campustrade.mapper.ProductMapper;
import com.campustrade.mapper.UserWantMapper;
import com.campustrade.service.AiAssistantService;
import com.campustrade.service.FileStorageService;
import com.campustrade.service.ProductService;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserWantMapper userWantMapper;

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public Product publishProduct(Long userId, ProductDTO dto) {
        Product product = new Product();
        product.setUserId(userId);
        applyProductForm(product, dto);
        resetAuditFields(product);

        this.save(product);
        applyAiAudit(product);
        fillProductDetails(product);
        return product;
    }

    @Override
    public Product updateProduct(Long userId, Long productId, ProductDTO dto) {
        Product product = requireProduct(productId);
        ensureOwner(product, userId);

        if ("SOLD".equals(product.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_ALREADY_SOLD);
        }

        String previousImages = product.getImages();
        applyProductForm(product, dto);
        resetAuditFields(product);
        this.updateById(product);
        cleanupRemovedImages(previousImages, product.getImages());
        applyAiAudit(product);
        fillProductDetails(product);
        return product;
    }

    @Override
    public void deleteProduct(Long userId, Long productId) {
        Product product = requireProduct(productId);
        ensureOwner(product, userId);
        cleanupRemovedImages(product.getImages(), null);
        this.removeById(productId);
    }

    @Override
    public void offShelfProduct(Long userId, Long productId) {
        Product product = requireProduct(productId);
        ensureOwner(product, userId);

        if ("SOLD".equals(product.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_ALREADY_SOLD);
        }

        product.setStatus("OFF_SHELF");
        this.updateById(product);
    }

    @Override
    public void onShelfProduct(Long userId, Long productId) {
        Product product = requireProduct(productId);
        ensureOwner(product, userId);

        if ("SOLD".equals(product.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_ALREADY_SOLD);
        }
        ensureAuditApproved(product);

        product.setStatus("ON_SALE");
        this.updateById(product);
    }

    @Override
    public Product approveProduct(Long adminUserId, Long productId, String auditComment) {
        Product product = requireProduct(productId);
        product.setAuditStatus("APPROVED");
        product.setAuditComment(StrUtil.emptyToNull(StrUtil.trim(auditComment)));
        product.setAuditBy(adminUserId);
        product.setAuditTime(LocalDateTime.now());
        product.setAuditSource("ADMIN");
        product.setManualReviewRecommended(false);
        if (!"SOLD".equals(product.getStatus())) {
            product.setStatus("ON_SALE");
        }
        this.updateById(product);
        fillProductDetails(product);
        return product;
    }

    @Override
    public Product rejectProduct(Long adminUserId, Long productId, String auditComment) {
        Product product = requireProduct(productId);
        product.setAuditStatus("REJECTED");
        product.setAuditComment(StrUtil.emptyToNull(StrUtil.trim(auditComment)));
        product.setAuditBy(adminUserId);
        product.setAuditTime(LocalDateTime.now());
        product.setAuditSource("ADMIN");
        product.setManualReviewRecommended(false);
        if (!"SOLD".equals(product.getStatus())) {
            product.setStatus("OFF_SHELF");
        }
        this.updateById(product);
        fillProductDetails(product);
        return product;
    }

    @Override
    public Product aiReviewProduct(Long productId) {
        Product product = requireProduct(productId);
        applyAiAudit(product);
        fillProductDetails(product);
        return product;
    }

    @Override
    public Product getProductDetail(Long productId, Long currentUserId) {
        Product product = requireProduct(productId);

        boolean ownerViewing = currentUserId != null && product.getUserId().equals(currentUserId);
        boolean adminViewing = isAdmin(currentUserId);
        boolean publicVisible = isPublicVisible(product);

        if (!publicVisible && !ownerViewing && !adminViewing) {
            if ("REJECTED".equals(resolveAuditStatus(product))) {
                throw new BusinessException(ErrorCode.PRODUCT_AUDIT_REJECTED);
            }
            if ("PENDING".equals(resolveAuditStatus(product))) {
                throw new BusinessException(ErrorCode.PRODUCT_AUDITING);
            }
            throw new BusinessException(ErrorCode.PRODUCT_OFF_SHELF);
        }

        fillProductDetails(product);

        if (currentUserId != null) {
            LambdaQueryWrapper<UserWant> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserWant::getUserId, currentUserId)
                   .eq(UserWant::getProductId, productId);
            product.setIsWanted(userWantMapper.selectCount(wrapper) > 0);
        }

        return product;
    }

    @Override
    public Page<Product> getMyProductPage(Long userId, Integer page, Integer size, String status) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Product::getUserId, userId);

        if (StrUtil.isNotBlank(status)) {
            if ("PENDING".equals(status) || "APPROVED".equals(status) || "REJECTED".equals(status)) {
                wrapper.eq(Product::getAuditStatus, status);
                if ("APPROVED".equals(status)) {
                    wrapper.ne(Product::getStatus, "SOLD");
                }
            } else {
                wrapper.eq(Product::getStatus, status);
            }
        }

        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> result = this.page(pageParam, wrapper);
        attachUsers(result);
        return result;
    }

    @Override
    public Page<Product> getMyWantedProductPage(Long userId, Integer page, Integer size) {
        Page<UserWant> wantPage = new Page<>(page, size);
        LambdaQueryWrapper<UserWant> wantWrapper = new LambdaQueryWrapper<>();
        wantWrapper.eq(UserWant::getUserId, userId)
                .orderByDesc(UserWant::getCreateTime)
                .orderByDesc(UserWant::getId);

        Page<UserWant> wantResult = userWantMapper.selectPage(wantPage, wantWrapper);
        List<UserWant> wantRecords = wantResult.getRecords();
        List<Long> productIds = wantRecords.stream()
                .map(UserWant::getProductId)
                .filter(id -> id != null)
                .toList();

        Page<Product> result = new Page<>(page, size, wantResult.getTotal());
        if (productIds.isEmpty()) {
            result.setRecords(new ArrayList<>());
            return result;
        }

        LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
        productWrapper.in(Product::getId, productIds);
        List<Product> rawProducts = this.list(productWrapper);

        Map<Long, Product> productMap = rawProducts.stream()
                .filter(this::isPublicVisible)
                .collect(Collectors.toMap(Product::getId, product -> product, (left, right) -> left, LinkedHashMap::new));

        List<Product> products = new ArrayList<>();
        for (Long productId : productIds) {
            Product product = productMap.get(productId);
            if (product != null) {
                fillProductDetails(product);
                product.setIsWanted(true);
                products.add(product);
            }
        }

        result.setRecords(products);
        return result;
    }

    @Override
    public Page<Product> getProductPage(Integer page, Integer size, String keyword, String category,
                                        String conditionLevel, String sortBy) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Product::getStatus, "ON_SALE")
               .and(w -> w.eq(Product::getAuditStatus, "APPROVED").or().isNull(Product::getAuditStatus));

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Product::getTitle, keyword)
                    .or()
                    .like(Product::getDescription, keyword));
        }

        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Product::getCategory, category);
        }

        if (StrUtil.isNotBlank(conditionLevel)) {
            wrapper.eq(Product::getConditionLevel, conditionLevel);
        }

        if ("recommend".equals(sortBy)) {
            wrapper.last("ORDER BY (SELECT COUNT(1) FROM orders o WHERE o.product_id = product.id AND o.status = 'COMPLETED' AND o.deleted = 0) DESC, want_count DESC, view_count DESC, create_time DESC");
        } else if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(Product::getPrice);
        } else if ("want_count".equals(sortBy)) {
            wrapper.orderByDesc(Product::getWantCount);
        } else {
            wrapper.orderByDesc(Product::getCreateTime);
        }

        Page<Product> result = this.page(pageParam, wrapper);
        attachUsers(result);
        return result;
    }

    @Override
    public List<Product> listAiReferenceProducts(String keyword, String category, String conditionLevel, Integer limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, "ON_SALE")
                .and(w -> w.eq(Product::getAuditStatus, "APPROVED").or().isNull(Product::getAuditStatus));

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Product::getTitle, keyword)
                    .or()
                    .like(Product::getDescription, keyword));
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Product::getCategory, category);
        }
        if (StrUtil.isNotBlank(conditionLevel)) {
            wrapper.eq(Product::getConditionLevel, conditionLevel);
        }

        int safeLimit = Math.max(1, Math.min(limit == null ? 5 : limit, 10));
        wrapper.last("ORDER BY (SELECT COUNT(1) FROM orders o WHERE o.product_id = product.id AND o.status = 'COMPLETED' AND o.deleted = 0) DESC, want_count DESC, view_count DESC, create_time DESC LIMIT " + safeLimit);

        List<Product> products = this.list(wrapper);
        products.forEach(this::fillProductDetails);
        return products;
    }

    @Override
    public Page<Product> getAdminProductPage(Integer page, Integer size, String auditStatus, String keyword) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(auditStatus)) {
            wrapper.eq(Product::getAuditStatus, auditStatus);
        }

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Product::getTitle, keyword)
                    .or()
                    .like(Product::getDescription, keyword));
        }

        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> result = this.page(pageParam, wrapper);
        attachUsers(result);
        return result;
    }

    @Override
    public void wantProduct(Long userId, Long productId) {
        Product product = requireProduct(productId);
        ensurePublicVisible(product);

        LambdaQueryWrapper<UserWant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserWant::getUserId, userId)
               .eq(UserWant::getProductId, productId);

        if (userWantMapper.selectCount(wrapper) > 0) {
            return;
        }

        UserWant userWant = new UserWant();
        userWant.setUserId(userId);
        userWant.setProductId(productId);
        userWantMapper.insert(userWant);

        product.setWantCount(product.getWantCount() + 1);
        this.updateById(product);
    }

    @Override
    public void unWantProduct(Long userId, Long productId) {
        LambdaQueryWrapper<UserWant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserWant::getUserId, userId)
               .eq(UserWant::getProductId, productId);

        if (userWantMapper.delete(wrapper) > 0) {
            Product product = this.getById(productId);
            if (product != null) {
                product.setWantCount(Math.max(0, product.getWantCount() - 1));
                this.updateById(product);
            }
        }
    }

    @Override
    public void incrementViewCount(Long productId) {
        Product product = this.getById(productId);
        if (product != null) {
            product.setWantCount(product.getWantCount() == null ? 0 : product.getWantCount());
            product.setViewCount((product.getViewCount() == null ? 0 : product.getViewCount()) + 1);
            this.updateById(product);
        }
    }

    private void applyProductForm(Product product, ProductDTO dto) {
        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setCategory(dto.getCategory());
        product.setConditionLevel(dto.getConditionLevel());
        product.setImages(dto.getImages());
        product.setTradeLocation(dto.getTradeLocation());
        product.setLatitude(dto.getLatitude());
        product.setLongitude(dto.getLongitude());
        product.setViewCount(product.getViewCount() == null ? 0 : product.getViewCount());
        product.setWantCount(product.getWantCount() == null ? 0 : product.getWantCount());
    }

    private void resetAuditFields(Product product) {
        product.setStatus("OFF_SHELF");
        product.setAuditStatus("PENDING");
        product.setAuditComment(null);
        product.setAuditBy(null);
        product.setAuditTime(null);
        product.setAuditSource("AI");
        product.setAiAuditReason(null);
        product.setManualReviewRecommended(false);
    }

    private void applyAiAudit(Product product) {
        User seller = userService.getUserById(product.getUserId());
        AiProductAuditDecisionDTO decision = aiAssistantService.reviewProduct(product, seller);
        product.setAuditSource("AI");
        product.setAiAuditReason(StrUtil.emptyToNull(StrUtil.trim(decision.getReason())));
        product.setAuditComment(StrUtil.emptyToNull(StrUtil.trim(decision.getSummary())));
        product.setAuditBy(null);
        product.setAuditTime(LocalDateTime.now());
        boolean reviewRequired = !decision.isSuccess() || "REVIEW".equals(decision.getDecision());
        product.setManualReviewRecommended(reviewRequired);

        if ("APPROVED".equals(decision.getDecision())) {
            product.setAuditStatus("APPROVED");
            if (!"SOLD".equals(product.getStatus())) {
                product.setStatus("ON_SALE");
            }
        } else if ("REJECTED".equals(decision.getDecision())) {
            product.setAuditStatus("REJECTED");
            if (!"SOLD".equals(product.getStatus())) {
                product.setStatus("OFF_SHELF");
            }
        } else {
            product.setAuditStatus("PENDING");
            if (!"SOLD".equals(product.getStatus())) {
                product.setStatus("OFF_SHELF");
            }
        }
        this.updateById(product);
    }

    private Product requireProduct(Long productId) {
        Product product = this.getById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    private void ensureOwner(Product product, Long userId) {
        if (!product.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权操作他人商品");
        }
    }

    private void ensureAuditApproved(Product product) {
        String auditStatus = resolveAuditStatus(product);
        if ("PENDING".equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PRODUCT_AUDITING);
        }
        if ("REJECTED".equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PRODUCT_AUDIT_REJECTED);
        }
    }

    private void ensurePublicVisible(Product product) {
        if (!isPublicVisible(product)) {
            if ("PENDING".equals(resolveAuditStatus(product))) {
                throw new BusinessException(ErrorCode.PRODUCT_AUDITING);
            }
            if ("REJECTED".equals(resolveAuditStatus(product))) {
                throw new BusinessException(ErrorCode.PRODUCT_AUDIT_REJECTED);
            }
            throw new BusinessException(ErrorCode.PRODUCT_OFF_SHELF);
        }
    }

    private boolean isPublicVisible(Product product) {
        return "ON_SALE".equals(product.getStatus()) && "APPROVED".equals(resolveAuditStatus(product));
    }

    private String resolveAuditStatus(Product product) {
        return StrUtil.blankToDefault(product.getAuditStatus(), "APPROVED");
    }

    private boolean isAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        User user = userService.getUserById(userId);
        return user != null && "ADMIN".equals(user.getRole());
    }

    private void fillProductDetails(Product product) {
        if (product == null) {
            return;
        }

        product.setAuditStatus(resolveAuditStatus(product));
        product.setWantCount(product.getWantCount() == null ? 0 : product.getWantCount());
        product.setViewCount(product.getViewCount() == null ? 0 : product.getViewCount());
        product.setAuditSource(StrUtil.blankToDefault(product.getAuditSource(), product.getAuditBy() == null ? "AI" : "ADMIN"));
        product.setManualReviewRecommended(Boolean.TRUE.equals(product.getManualReviewRecommended()));

        User user = userService.getUserById(product.getUserId());
        product.setUser(user);

        if (product.getAuditBy() != null) {
            product.setAuditor(userService.getUserById(product.getAuditBy()));
        }
    }

    private void attachUsers(Page<Product> pageResult) {
        pageResult.getRecords().forEach(this::fillProductDetails);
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

            return java.util.Arrays.stream(normalized.split(","))
                    .map(String::trim)
                    .map(value -> value.replaceAll("^\"|\"$", ""))
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toCollection(HashSet::new));
        } catch (Exception e) {
            return new HashSet<>();
        }
    }
}
