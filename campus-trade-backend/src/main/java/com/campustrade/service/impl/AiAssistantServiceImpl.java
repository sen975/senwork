package com.campustrade.service.impl;

import cn.hutool.core.util.StrUtil;
import com.campustrade.config.AiProperties;
import com.campustrade.dto.AiChatProductItemDTO;
import com.campustrade.dto.AiChatRequestDTO;
import com.campustrade.dto.AiChatResponseDTO;
import com.campustrade.dto.AiPricingDTO;
import com.campustrade.dto.AiProductAuditDecisionDTO;
import com.campustrade.dto.AiReportDecisionDTO;
import com.campustrade.dto.AiSuggestionResponse;
import com.campustrade.entity.Order;
import com.campustrade.entity.Product;
import com.campustrade.entity.Report;
import com.campustrade.entity.User;
import com.campustrade.service.AiAssistantService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);
    private static final DateTimeFormatter LOG_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AiProperties aiProperties;
    private final RestTemplate aiRestTemplate;
    private final ObjectMapper objectMapper;

    public AiAssistantServiceImpl(AiProperties aiProperties,
                                  @Qualifier("aiRestTemplate") RestTemplate aiRestTemplate,
                                  ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.aiRestTemplate = aiRestTemplate;
        this.objectMapper = objectMapper;
        log.info("AI config initialized: enabled={}, apiUrl={}, model={}, connectTimeoutMs={}, readTimeoutMs={}, retryCount={}, retryBackoffMs={}, apiKeyPresent={}, apiKeyPrefix={}, apiKeyPath={}",
                aiProperties.isEnabled(), aiProperties.getApiUrl(), aiProperties.getModel(),
                aiProperties.resolveConnectTimeoutMs(), aiProperties.resolveReadTimeoutMs(),
                aiProperties.resolveRetryCount(), aiProperties.resolveRetryBackoffMs(),
                StrUtil.isNotBlank(resolveApiKey()), maskApiKey(resolveApiKey()), aiProperties.getApiKeyPath());
    }

    @Override
    public AiSuggestionResponse buildPricingSuggestion(AiPricingDTO dto, User seller, List<Product> referenceProducts) {
        String scene = "product_pricing";
        String prompt = buildPricingPrompt(dto, seller, referenceProducts);
        AiSuggestionResponse fallback = buildPricingFallback(dto, seller, referenceProducts);
        try {
            String content = requestTextContent(scene, prompt,
                    buildAuditMeta(scene, dto.getTitle(), referenceProducts == null ? 0 : referenceProducts.size()));
            AiSuggestionResponse result = new AiSuggestionResponse();
            result.setEnabled(true);
            result.setSuccess(true);
            result.setScene(scene);
            result.setTitle("AI 定价建议");
            result.setSummary(extractSummary(content));
            result.setSuggestion(content.trim());
            result.setReason("由 AI 结合当前业务上下文生成");
            result.setRawContent(content.trim());
            return result;
        } catch (Exception e) {
            return fillPricingFallbackError(fallback, e);
        }
    }

    @Override
    public AiProductAuditDecisionDTO reviewProduct(Product product, User seller) {
        String scene = "product_audit";
        try {
            String content = requestTextContent(scene, buildProductAuditPrompt(product, seller),
                    buildAuditMeta(scene, product == null ? null : product.getTitle(), product == null ? null : product.getId()));
            AiProductAuditDecisionDTO result = parseProductAuditDecision(content);
            result.setEnabled(true);
            result.setSuccess(true);
            result.setRawContent(content.trim());
            return result;
        } catch (Exception e) {
            return buildProductAuditFallback(e.getMessage());
        }
    }

    @Override
    public AiReportDecisionDTO reviewOrderReport(Report report, Order order, User reporter, User reportedUser) {
        String scene = "order_report_review";
        try {
            String content = requestTextContent(scene, buildReportReviewPrompt(report, order, reporter, reportedUser),
                    buildAuditMeta(scene, order == null ? null : order.getOrderNo(), report == null ? null : report.getId()));
            AiReportDecisionDTO result = parseReportDecision(content);
            result.setEnabled(true);
            result.setSuccess(true);
            result.setRawContent(content.trim());
            return result;
        } catch (Exception e) {
            return buildReportFallback(e.getMessage());
        }
    }

    @Override
    public AiChatResponseDTO recommendProducts(AiChatRequestDTO dto, User user, List<Product> candidateProducts) {
        String scene = "product_recommendation";
        AiChatResponseDTO fallback = buildChatFallback(dto, candidateProducts);
        try {
            String content = requestTextContent(scene, buildProductRecommendationPrompt(dto, user, candidateProducts),
                    buildAuditMeta(scene, dto.getMessage(), candidateProducts == null ? 0 : candidateProducts.size()));
            AiChatResponseDTO result = parseChatResponse(content, candidateProducts);
            result.setEnabled(true);
            result.setSuccess(true);
            result.setScene(scene);
            result.setTitle("AI 商品推荐");
            result.setRawContent(content.trim());
            return result;
        } catch (Exception e) {
            fallback.setSuccess(false);
            fallback.setErrorMessage(resolveUnavailableMessage(e));
            return fallback;
        }
    }

    private AiSuggestionResponse fillPricingFallbackError(AiSuggestionResponse fallback, Exception e) {
        if (isAiNotConfigured()) {
            fallback.setEnabled(false);
            fallback.setSuccess(false);
            fallback.setErrorMessage("AI 服务未配置，已返回规则建议");
            writeLog("product_pricing", false, fallback.getErrorMessage(), null);
            return fallback;
        }
        if (e instanceof ResourceAccessException) {
            fallback.setEnabled(true);
            fallback.setSuccess(false);
            fallback.setErrorMessage("AI 响应超时，已返回规则估价结果");
            writeLog("product_pricing", false, e.getMessage(), null);
            return fallback;
        }
        fallback.setEnabled(true);
        fallback.setSuccess(false);
        fallback.setErrorMessage("AI 服务暂不可用，已返回规则估价结果");
        writeLog("product_pricing", false, e.getMessage(), null);
        return fallback;
    }

    private String requestTextContent(String scene, String prompt, Map<String, Object> meta) {
        String apiKey = resolveApiKey();
        if (!aiProperties.isEnabled() || StrUtil.isBlank(aiProperties.getApiUrl()) || StrUtil.isBlank(apiKey)) {
            writeLog(scene, false, "AI ?????", meta);
            throw new IllegalStateException("AI ?????");
        }

        int maxAttempts = aiProperties.resolveRetryCount() + 1;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);

                Map<String, Object> body = new LinkedHashMap<>();
                body.put("model", aiProperties.getModel());
                body.put("input", prompt);
                body.put("max_output_tokens", aiProperties.getMaxTokens());

                log.info("Requesting AI suggestion: scene={}, attempt={}/{}, apiUrl={}, model={}, connectTimeoutMs={}, readTimeoutMs={}, apiKeyPresent={}, apiKeyPrefix={}, apiKeyPath={}",
                        scene, attempt, maxAttempts, aiProperties.getApiUrl(), aiProperties.getModel(),
                        aiProperties.resolveConnectTimeoutMs(), aiProperties.resolveReadTimeoutMs(),
                        StrUtil.isNotBlank(apiKey), maskApiKey(apiKey), aiProperties.getApiKeyPath());

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = aiRestTemplate.exchange(aiProperties.getApiUrl(), HttpMethod.POST, request, String.class);
                String content = extractTextContent(response.getBody());
                if (StrUtil.isBlank(content)) {
                    throw new IllegalStateException("AI ??????");
                }
                writeLog(scene, true, "AI ??????", meta);
                return content;
            } catch (HttpStatusCodeException e) {
                log.warn("AI suggestion failed for scene {} with status {} and body {}", scene, e.getStatusCode(), e.getResponseBodyAsString());
                writeLog(scene, false, e.getMessage(), meta);
                throw e;
            } catch (ResourceAccessException e) {
                log.warn("AI suggestion timed out for scene {} on attempt {}/{}: {}", scene, attempt, maxAttempts, e.getMessage());
                if (attempt >= maxAttempts) {
                    writeLog(scene, false, e.getMessage(), meta);
                    throw e;
                }
                sleepBeforeRetry(scene, attempt, maxAttempts);
            } catch (Exception e) {
                log.warn("AI suggestion failed for scene {}: {}", scene, e.getMessage());
                writeLog(scene, false, e.getMessage(), meta);
                throw new IllegalStateException(e.getMessage(), e);
            }
        }

        throw new IllegalStateException("AI request ended without response");
    }

    private void sleepBeforeRetry(String scene, int attempt, int maxAttempts) {
        int backoffMs = aiProperties.resolveRetryBackoffMs();
        if (backoffMs <= 0) {
            return;
        }
        try {
            log.info("Retrying AI suggestion for scene {} after timeout, next attempt {}/{} in {} ms", scene, attempt + 1, maxAttempts, backoffMs);
            Thread.sleep(backoffMs);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private String buildPricingPrompt(AiPricingDTO dto, User seller, List<Product> referenceProducts) {
        StringBuilder builder = new StringBuilder();
        builder.append("你是校园二手交易平台的 AI 客服。请根据商品信息、卖家信誉分与参考商品，为卖家给出中文定价建议。\n");
        builder.append("输出格式：建议价格区间、推荐发布价、2-3条理由、1条出售建议。\n");
        builder.append("商品标题：").append(nullToDash(dto.getTitle())).append("\n");
        builder.append("商品描述：").append(nullToDash(dto.getDescription())).append("\n");
        builder.append("分类：").append(nullToDash(dto.getCategory())).append("\n");
        builder.append("成色：").append(nullToDash(dto.getConditionLevel())).append("\n");
        builder.append("原价：").append(formatPrice(dto.getOriginalPrice())).append("\n");
        builder.append("卖家信誉分：").append(seller == null ? "--" : seller.getCreditScore()).append("\n");
        builder.append("参考商品：\n").append(formatProducts(referenceProducts));
        return builder.toString();
    }

    private String buildProductAuditPrompt(Product product, User seller) {
        StringBuilder builder = new StringBuilder();
        builder.append("你是校园二手交易平台的商品审核助手。请根据商品信息判断是否允许商品上架。\n");
        builder.append("审核重点：是否为正常校园二手商品、描述是否充分、价格是否明显异常、是否存在高风险或违规迹象。\n");
        builder.append("如果信息不足或存在明显风险但不能完全确定，请给 REVIEW。\n");
        builder.append("只按以下格式输出：\n");
        builder.append("DECISION: APPROVE 或 REJECT 或 REVIEW\n");
        builder.append("SUMMARY: 一句话总结\n");
        builder.append("REASON: 审核理由\n");
        builder.append("商品标题：").append(product == null ? "--" : nullToDash(product.getTitle())).append("\n");
        builder.append("商品描述：").append(product == null ? "--" : nullToDash(product.getDescription())).append("\n");
        builder.append("价格：").append(product == null ? "--" : formatPrice(product.getPrice())).append("\n");
        builder.append("原价：").append(product == null ? "--" : formatPrice(product.getOriginalPrice())).append("\n");
        builder.append("分类：").append(product == null ? "--" : nullToDash(product.getCategory())).append("\n");
        builder.append("成色：").append(product == null ? "--" : nullToDash(product.getConditionLevel())).append("\n");
        builder.append("交易地点：").append(product == null ? "--" : nullToDash(product.getTradeLocation())).append("\n");
        builder.append("卖家信誉分：").append(seller == null ? "--" : seller.getCreditScore()).append("\n");
        return builder.toString();
    }

    private String buildReportReviewPrompt(Report report, Order order, User reporter, User reportedUser) {
        StringBuilder builder = new StringBuilder();
        builder.append("你是校园二手交易平台的投诉首审助手。请根据订单与投诉信息给出首次核对结论。\n");
        builder.append("如果投诉理由较充分、需要平台支持处理，给 RESOLVED；如果证据明显不足或不成立，给 REJECTED；如信息不足以判断，给 ESCALATE。\n");
        builder.append("只按以下格式输出：\n");
        builder.append("DECISION: RESOLVED 或 REJECTED 或 ESCALATE\n");
        builder.append("SUMMARY: 一句话总结\n");
        builder.append("HANDLE_RESULT: 给用户展示的处理说明\n");
        builder.append("REASON: 核对理由\n");
        builder.append("订单编号：").append(order == null ? "--" : nullToDash(order.getOrderNo())).append("\n");
        builder.append("订单商品：").append(order == null ? "--" : nullToDash(order.getProductTitle())).append("\n");
        builder.append("订单价格：").append(order == null ? "--" : formatPrice(order.getPrice())).append("\n");
        builder.append("订单状态：").append(order == null ? "--" : nullToDash(order.getStatus())).append("\n");
        builder.append("付款状态：").append(order == null ? "--" : nullToDash(order.getPaymentStatus())).append("\n");
        builder.append("退款状态：").append(order == null ? "--" : nullToDash(order.getRefundStatus())).append("\n");
        builder.append("投诉原因：").append(report == null ? "--" : nullToDash(report.getReason())).append("\n");
        builder.append("投诉描述：").append(report == null ? "--" : nullToDash(report.getDescription())).append("\n");
        builder.append("投诉人信誉分：").append(reporter == null ? "--" : reporter.getCreditScore()).append("\n");
        builder.append("被投诉人信誉分：").append(reportedUser == null ? "--" : reportedUser.getCreditScore()).append("\n");
        return builder.toString();
    }

    private String buildProductRecommendationPrompt(AiChatRequestDTO dto, User user, List<Product> candidateProducts) {
        StringBuilder builder = new StringBuilder();
        builder.append("你是校园二手交易平台导购助手。你只能基于给定候选商品推荐，不能编造商品。\n");
        builder.append("请根据用户问题筛选最合适的商品，并输出简洁中文回答。\n");
        builder.append("只按以下格式输出：\n");
        builder.append("SUMMARY: 一句话总结\n");
        builder.append("ANSWER: 对用户的自然语言回复\n");
        builder.append("每个推荐商品单独一行，格式：RECOMMEND: 商品ID|推荐理由\n");
        builder.append("最多输出 ").append(dto.getLimit() == null ? 5 : dto.getLimit()).append(" 个商品。\n");
        builder.append("用户问题：").append(nullToDash(dto.getMessage())).append("\n");
        builder.append("用户信誉分：").append(user == null ? "--" : user.getCreditScore()).append("\n");
        builder.append("筛选分类：").append(nullToDash(dto.getCategory())).append("\n");
        builder.append("筛选成色：").append(nullToDash(dto.getConditionLevel())).append("\n");
        builder.append("候选商品：\n").append(formatRecommendationCandidates(candidateProducts));
        return builder.toString();
    }

    private AiSuggestionResponse buildPricingFallback(AiPricingDTO dto, User seller, List<Product> referenceProducts) {
        AiSuggestionResponse response = new AiSuggestionResponse();
        response.setEnabled(true);
        response.setSuccess(false);
        response.setScene("product_pricing");
        response.setTitle("AI 定价建议");
        response.setRawContent(null);

        BigDecimal suggested = dto.getOriginalPrice();
        if (suggested == null || suggested.compareTo(BigDecimal.ZERO) <= 0) {
            suggested = averagePrice(referenceProducts);
        } else {
            BigDecimal factor = resolveConditionFactor(dto.getConditionLevel());
            suggested = suggested.multiply(factor);
        }
        if (seller != null && seller.getCreditScore() != null && seller.getCreditScore() >= 105) {
            suggested = suggested.multiply(new BigDecimal("1.03"));
        }
        suggested = normalizeMoney(suggested);
        BigDecimal min = normalizeMoney(suggested.multiply(new BigDecimal("0.95")));
        BigDecimal max = normalizeMoney(suggested.multiply(new BigDecimal("1.08")));

        response.setSummary(String.format("建议发布价 %s，合理区间 %s - %s。", formatPrice(suggested), formatPrice(min), formatPrice(max)));
        StringBuilder suggestion = new StringBuilder();
        suggestion.append("建议价格区间：").append(formatPrice(min)).append(" - ").append(formatPrice(max)).append("\n");
        suggestion.append("推荐发布价：").append(formatPrice(suggested)).append("\n");
        suggestion.append("- 理由：结合原价、成色和站内相似商品价格估算。\n");
        suggestion.append("- 理由：卖家信誉分越高，可适当保持价格稳定。\n");
        suggestion.append("- 理由：若希望更快出手，可在推荐价基础上下调 3%-5%。\n");
        suggestion.append("出售建议：标题突出品牌/型号，描述补充配件与使用时间，有助于提高转化。");
        response.setSuggestion(suggestion.toString().trim());
        response.setReason("基于商品原价、成色、卖家信誉分和站内参考商品生成");
        return response;
    }

    private AiProductAuditDecisionDTO buildProductAuditFallback(String message) {
        AiProductAuditDecisionDTO result = new AiProductAuditDecisionDTO();
        result.setEnabled(!isAiNotConfigured());
        result.setSuccess(false);
        result.setDecision("REVIEW");
        result.setSummary("AI 审核暂不可用，等待人工复核");
        result.setReason("当前无法稳定完成 AI 审核，请转由管理员复核商品信息。");
        result.setErrorMessage(resolveUnavailableMessage(message));
        return result;
    }

    private AiReportDecisionDTO buildReportFallback(String message) {
        AiReportDecisionDTO result = new AiReportDecisionDTO();
        result.setEnabled(!isAiNotConfigured());
        result.setSuccess(false);
        result.setDecision("ESCALATE");
        result.setSummary("AI 首审暂不可用，等待人工复核");
        result.setHandleResult("系统暂时无法完成 AI 首次核对，平台将转入人工复核。");
        result.setReason("当前无法稳定完成 AI 投诉首审，请转交管理员处理。");
        result.setErrorMessage(resolveUnavailableMessage(message));
        return result;
    }

    private AiChatResponseDTO buildChatFallback(AiChatRequestDTO dto, List<Product> candidateProducts) {
        AiChatResponseDTO response = new AiChatResponseDTO();
        response.setEnabled(true);
        response.setSuccess(true);
        response.setScene("product_recommendation");
        response.setTitle("AI 商品推荐");
        response.setSummary("已根据站内商品为你筛选推荐结果");
        response.setAnswer("我先根据你当前的问题筛选了站内更匹配的商品，你可以优先查看这些结果。");
        response.setProducts(buildFallbackProductItems(candidateProducts, dto == null ? null : dto.getLimit()));
        return response;
    }

    private AiProductAuditDecisionDTO parseProductAuditDecision(String content) {
        AiProductAuditDecisionDTO result = new AiProductAuditDecisionDTO();
        String decision = normalizeDecision(readPrefixedValue(content, "DECISION:"));
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision) && !"REVIEW".equals(decision)) {
            throw new IllegalStateException("AI 商品审核结论不合法");
        }
        result.setDecision(decision);
        result.setSummary(defaultIfBlank(readPrefixedValue(content, "SUMMARY:"), extractSummary(content)));
        result.setReason(defaultIfBlank(readPrefixedValue(content, "REASON:"), extractSummary(content)));
        return result;
    }

    private AiReportDecisionDTO parseReportDecision(String content) {
        AiReportDecisionDTO result = new AiReportDecisionDTO();
        String decision = normalizeReportDecision(readPrefixedValue(content, "DECISION:"));
        if (!"RESOLVED".equals(decision) && !"REJECTED".equals(decision) && !"ESCALATE".equals(decision)) {
            throw new IllegalStateException("AI 投诉审核结论不合法");
        }
        result.setDecision(decision);
        result.setSummary(defaultIfBlank(readPrefixedValue(content, "SUMMARY:"), extractSummary(content)));
        result.setHandleResult(defaultIfBlank(readPrefixedValue(content, "HANDLE_RESULT:"), result.getSummary()));
        result.setReason(defaultIfBlank(readPrefixedValue(content, "REASON:"), result.getSummary()));
        return result;
    }

    private AiChatResponseDTO parseChatResponse(String content, List<Product> candidateProducts) {
        Map<Long, Product> productMap = new LinkedHashMap<>();
        if (!CollectionUtils.isEmpty(candidateProducts)) {
            for (Product product : candidateProducts) {
                if (product != null && product.getId() != null) {
                    productMap.put(product.getId(), product);
                }
            }
        }

        List<AiChatProductItemDTO> items = new ArrayList<>();
        for (String line : splitLines(content)) {
            if (!line.startsWith("RECOMMEND:")) {
                continue;
            }
            String value = StrUtil.trim(line.substring("RECOMMEND:".length()));
            String[] parts = value.split("\\|", 2);
            if (parts.length == 0) {
                continue;
            }
            Long productId = parseLong(parts[0]);
            Product product = productId == null ? null : productMap.get(productId);
            if (product == null) {
                continue;
            }
            AiChatProductItemDTO item = toChatProductItem(product, parts.length > 1 ? StrUtil.trim(parts[1]) : null);
            boolean exists = items.stream().anyMatch(current -> productId.equals(current.getProductId()));
            if (!exists) {
                items.add(item);
            }
        }

        if (items.isEmpty()) {
            items = buildFallbackProductItems(candidateProducts, 3);
        }

        AiChatResponseDTO result = new AiChatResponseDTO();
        result.setSummary(defaultIfBlank(readPrefixedValue(content, "SUMMARY:"), "已根据站内商品给出推荐"));
        result.setAnswer(defaultIfBlank(readPrefixedValue(content, "ANSWER:"), extractSummary(content)));
        result.setProducts(items);
        return result;
    }

    private List<AiChatProductItemDTO> buildFallbackProductItems(List<Product> products, Integer limit) {
        List<AiChatProductItemDTO> items = new ArrayList<>();
        if (CollectionUtils.isEmpty(products)) {
            return items;
        }
        int safeLimit = Math.max(1, Math.min(limit == null ? 3 : limit, products.size()));
        for (int i = 0; i < safeLimit; i++) {
            Product product = products.get(i);
            items.add(toChatProductItem(product, buildFallbackReason(product)));
        }
        return items;
    }

    private AiChatProductItemDTO toChatProductItem(Product product, String reason) {
        AiChatProductItemDTO item = new AiChatProductItemDTO();
        item.setProductId(product.getId());
        item.setTitle(product.getTitle());
        item.setPrice(product.getPrice());
        item.setCoverImage(extractFirstImage(product.getImages()));
        item.setRoutePath(product.getId() == null ? null : "/product/" + product.getId());
        item.setReason(defaultIfBlank(reason, buildFallbackReason(product)));
        return item;
    }

    private String buildFallbackReason(Product product) {
        StringBuilder builder = new StringBuilder();
        builder.append("价格 ").append(formatPrice(product.getPrice()));
        if (StrUtil.isNotBlank(product.getConditionLevel())) {
            builder.append("，成色 ").append(product.getConditionLevel());
        }
        if (StrUtil.isNotBlank(product.getTradeLocation())) {
            builder.append("，可在 ").append(product.getTradeLocation()).append(" 交易");
        }
        return builder.toString();
    }

    private String formatRecommendationCandidates(List<Product> products) {
        if (CollectionUtils.isEmpty(products)) {
            return "- 暂无候选商品";
        }
        StringBuilder builder = new StringBuilder();
        for (Product product : products) {
            builder.append("商品ID=").append(product.getId())
                    .append("；标题=").append(nullToDash(product.getTitle()))
                    .append("；价格=").append(formatPrice(product.getPrice()))
                    .append("；分类=").append(nullToDash(product.getCategory()))
                    .append("；成色=").append(nullToDash(product.getConditionLevel()))
                    .append("；地点=").append(nullToDash(product.getTradeLocation()))
                    .append("；热度=").append(product.getWantCount() == null ? 0 : product.getWantCount())
                    .append("；浏览=").append(product.getViewCount() == null ? 0 : product.getViewCount())
                    .append("\n");
        }
        return builder.toString().trim();
    }

    private String extractTextContent(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode outputTextNode = root.path("output_text");
        String outputText = extractResponseText(outputTextNode);
        if (StrUtil.isNotBlank(outputText)) {
            return outputText;
        }
        JsonNode outputNode = root.path("output");
        if (!outputNode.isArray()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (JsonNode item : outputNode) {
            JsonNode contentNode = item.path("content");
            String text = extractResponseText(contentNode);
            if (StrUtil.isBlank(text)) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append("\n");
            }
            builder.append(text);
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private String extractResponseText(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        if (node.isTextual()) {
            String text = node.asText(null);
            return StrUtil.isBlank(text) ? null : text.trim();
        }
        if (!node.isArray()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (JsonNode item : node) {
            String text = null;
            if (item.isTextual()) {
                text = item.asText(null);
            } else if ("output_text".equals(item.path("type").asText())) {
                text = item.path("text").asText(null);
            }
            if (StrUtil.isBlank(text)) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append("\n");
            }
            builder.append(text.trim());
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private String extractSummary(String content) {
        if (StrUtil.isBlank(content)) {
            return null;
        }
        String normalized = content.trim().replace("\r", "");
        int lineBreak = normalized.indexOf('\n');
        String firstLine = lineBreak >= 0 ? normalized.substring(0, lineBreak) : normalized;
        return firstLine.length() > 80 ? firstLine.substring(0, 80) : firstLine;
    }

    private String formatProducts(List<Product> products) {
        if (CollectionUtils.isEmpty(products)) {
            return "- 暂无候选商品";
        }
        StringBuilder builder = new StringBuilder();
        int limit = Math.min(products.size(), 5);
        for (int i = 0; i < limit; i++) {
            Product product = products.get(i);
            builder.append(i + 1)
                    .append(". 标题：").append(nullToDash(product.getTitle()))
                    .append("；价格：").append(formatPrice(product.getPrice()))
                    .append("；分类：").append(nullToDash(product.getCategory()))
                    .append("；成色：").append(nullToDash(product.getConditionLevel()))
                    .append("；想要人数：").append(product.getWantCount() == null ? 0 : product.getWantCount())
                    .append("；浏览量：").append(product.getViewCount() == null ? 0 : product.getViewCount())
                    .append("；卖家信誉分：").append(product.getUser() == null ? "--" : product.getUser().getCreditScore())
                    .append("\n");
        }
        return builder.toString().trim();
    }

    private BigDecimal resolveConditionFactor(String conditionLevel) {
        if ("全新".equals(conditionLevel)) {
            return new BigDecimal("0.80");
        }
        if ("几乎全新".equals(conditionLevel)) {
            return new BigDecimal("0.72");
        }
        if ("轻微使用痕迹".equals(conditionLevel)) {
            return new BigDecimal("0.62");
        }
        if ("明显使用痕迹".equals(conditionLevel)) {
            return new BigDecimal("0.50");
        }
        return new BigDecimal("0.65");
    }

    private BigDecimal averagePrice(List<Product> products) {
        if (CollectionUtils.isEmpty(products)) {
            return new BigDecimal("50.00");
        }
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;
        for (Product product : products) {
            if (product != null && product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(product.getPrice());
                count++;
            }
        }
        if (count == 0) {
            return new BigDecimal("50.00");
        }
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal normalizeMoney(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("1.00");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String formatPrice(BigDecimal price) {
        return price == null ? "--" : "￥" + normalizeMoney(price);
    }

    private String nullToDash(String value) {
        return StrUtil.blankToDefault(StrUtil.trim(value), "--");
    }

    private String resolveApiKey() {
        if (StrUtil.isNotBlank(aiProperties.getApiKey())) {
            return aiProperties.getApiKey().trim();
        }
        if (StrUtil.isBlank(aiProperties.getApiKeyPath())) {
            return null;
        }
        try {
            Path apiKeyPath = Paths.get(aiProperties.getApiKeyPath().trim());
            String raw = Files.readString(apiKeyPath, StandardCharsets.UTF_8);
            JsonNode root = objectMapper.readTree(raw);
            String apiKey = root.path("OPENAI_API_KEY").asText(null);
            return StrUtil.isBlank(apiKey) ? null : apiKey.trim();
        } catch (Exception e) {
            log.warn("Failed to load AI API key from {}: {}", aiProperties.getApiKeyPath(), e.getMessage());
            return null;
        }
    }

    private String maskApiKey(String apiKey) {
        if (StrUtil.isBlank(apiKey)) {
            return "--";
        }
        String normalized = apiKey.trim();
        if (normalized.length() <= 6) {
            return normalized;
        }
        return normalized.substring(0, 6) + "***";
    }

    private Map<String, Object> buildAuditMeta(String scene, Object keyword, Object extra) {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("scene", scene);
        meta.put("keyword", keyword);
        meta.put("extra", extra);
        return meta;
    }

    private void writeLog(String scene, boolean success, String message, Map<String, Object> meta) {
        try {
            Path logDir = Paths.get(aiProperties.getLogDir());
            Files.createDirectories(logDir);
            Path logFile = logDir.resolve(LocalDate.now() + ".log");
            StringBuilder builder = new StringBuilder();
            builder.append('[').append(LocalDateTime.now().format(LOG_TIME_FORMATTER)).append("] ")
                    .append("scene=").append(scene)
                    .append(" success=").append(success)
                    .append(" message=").append(StrUtil.blankToDefault(message, "--"));
            if (meta != null && !meta.isEmpty()) {
                builder.append(" meta=").append(objectMapper.writeValueAsString(meta));
            }
            builder.append(System.lineSeparator());
            Files.writeString(logFile, builder.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            log.warn("Failed to write AI log: {}", e.getMessage());
        }
    }

    private boolean isAiNotConfigured() {
        return !aiProperties.isEnabled() || StrUtil.isBlank(aiProperties.getApiUrl()) || StrUtil.isBlank(resolveApiKey());
    }

    private String resolveUnavailableMessage(Exception e) {
        if (e instanceof ResourceAccessException) {
            return "AI 响应超时，已返回兜底结果";
        }
        return isAiNotConfigured() ? "AI 服务未配置" : "AI 服务暂不可用，已返回兜底结果";
    }

    private String resolveUnavailableMessage(String message) {
        if (StrUtil.containsIgnoreCase(message, "timeout")) {
            return "AI 响应超时，已返回兜底结果";
        }
        return isAiNotConfigured() ? "AI 服务未配置" : "AI 服务暂不可用，已返回兜底结果";
    }

    private String readPrefixedValue(String content, String prefix) {
        for (String line : splitLines(content)) {
            if (line.startsWith(prefix)) {
                return StrUtil.trim(line.substring(prefix.length()));
            }
        }
        return null;
    }

    private List<String> splitLines(String content) {
        if (StrUtil.isBlank(content)) {
            return List.of();
        }
        String[] lines = content.replace("\r", "").split("\n");
        List<String> results = new ArrayList<>(lines.length);
        for (String line : lines) {
            if (StrUtil.isNotBlank(line)) {
                results.add(line.trim());
            }
        }
        return results;
    }

    private String normalizeDecision(String decision) {
        if (StrUtil.isBlank(decision)) {
            return null;
        }
        String normalized = decision.trim().toUpperCase();
        if ("APPROVE".equals(normalized) || "APPROVED".equals(normalized)) {
            return "APPROVED";
        }
        if ("REJECT".equals(normalized) || "REJECTED".equals(normalized)) {
            return "REJECTED";
        }
        if ("REVIEW".equals(normalized) || "ESCALATE".equals(normalized)) {
            return "REVIEW";
        }
        return normalized;
    }

    private String normalizeReportDecision(String decision) {
        if (StrUtil.isBlank(decision)) {
            return null;
        }
        String normalized = decision.trim().toUpperCase();
        if ("RESOLVE".equals(normalized) || "RESOLVED".equals(normalized) || "APPROVE".equals(normalized)) {
            return "RESOLVED";
        }
        if ("REJECT".equals(normalized) || "REJECTED".equals(normalized)) {
            return "REJECTED";
        }
        if ("ESCALATE".equals(normalized) || "REVIEW".equals(normalized)) {
            return "ESCALATE";
        }
        return normalized;
    }

    private String defaultIfBlank(String value, String fallback) {
        return StrUtil.isBlank(value) ? fallback : value.trim();
    }

    private Long parseLong(String value) {
        try {
            return StrUtil.isBlank(value) ? null : Long.parseLong(value.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private String extractFirstImage(String images) {
        if (StrUtil.isBlank(images)) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(images);
            if (root.isArray() && root.size() > 0) {
                return root.get(0).asText(null);
            }
        } catch (Exception e) {
            log.debug("Failed to parse product images: {}", e.getMessage());
        }
        return images;
    }
}
