package com.campustrade.service.impl;

import com.campustrade.config.AiProperties;
import com.campustrade.dto.AiPricingDTO;
import com.campustrade.dto.AiSuggestionResponse;
import com.campustrade.entity.Product;
import com.campustrade.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiAssistantServiceImplTest {

    @TempDir
    Path tempDir;

    private AiProperties aiProperties;
    private RestTemplate restTemplate;
    private AiAssistantServiceImpl aiAssistantService;

    @BeforeEach
    void setUp() {
        aiProperties = new AiProperties();
        aiProperties.setEnabled(true);
        aiProperties.setApiUrl("https://example.com/v1/responses");
        aiProperties.setModel("gpt-5.4");
        aiProperties.setMaxTokens(1200);
        aiProperties.setLogDir(tempDir.resolve("ai-logs").toString());

        restTemplate = mock(RestTemplate.class);
    }

    @Test
    void shouldSendResponsesRequestAndParseOutputText() {
        aiProperties.setApiKey("test-key");
        aiAssistantService = new AiAssistantServiceImpl(aiProperties, restTemplate, new ObjectMapper());

        String responseBody = """
                {
                  "output": [
                    {
                      "content": [
                        {"type": "output_text", "text": "建议价格区间：¥3200 - ¥3500\\n推荐发布价：¥3399\\n- 理由：成色较好\\n出售建议：可强调电池健康度"}
                      ]
                    }
                  ]
                }
                """;
        when(restTemplate.exchange(eq(aiProperties.getApiUrl()), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(responseBody));

        AiSuggestionResponse response = aiAssistantService.buildPricingSuggestion(buildPricingDto(), buildSeller(), buildReferenceProducts());

        assertTrue(response.isEnabled());
        assertTrue(response.isSuccess());
        assertEquals("product_pricing", response.getScene());
        assertEquals("AI 定价建议", response.getTitle());
        assertEquals("建议价格区间：¥3200 - ¥3500", response.getSummary());
        assertTrue(response.getSuggestion().contains("推荐发布价：¥3399"));
        assertTrue(response.getRawContent().contains("出售建议"));
        assertNull(response.getErrorMessage());

        ArgumentCaptor<HttpEntity<?>> captor = ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).exchange(eq(aiProperties.getApiUrl()), eq(HttpMethod.POST), captor.capture(), eq(String.class));
        HttpEntity<?> requestEntity = captor.getValue();
        HttpHeaders headers = requestEntity.getHeaders();
        Object requestBodyObject = requestEntity.getBody();

        assertEquals("Bearer test-key", headers.getFirst(HttpHeaders.AUTHORIZATION));
        assertNull(headers.getFirst("anthropic-version"));
        assertTrue(requestBodyObject instanceof Map<?, ?>);

        Map<?, ?> requestBody = (Map<?, ?>) requestBodyObject;
        assertEquals("gpt-5.4", requestBody.get("model"));
        assertEquals(1200, requestBody.get("max_output_tokens"));
        assertTrue(String.valueOf(requestBody.get("input")).contains("iPad Air 5 64G"));
        assertTrue(String.valueOf(requestBody.get("input")).contains("卖家信誉分：108"));
        assertTrue(String.valueOf(requestBody.get("input")).contains("参考商品"));
        assertTrue(String.valueOf(requestBody.get("input")).contains("iPad Air 5"));
    }

    @Test
    void shouldLoadApiKeyFromAuthFilePath() throws Exception {
        Path authFile = tempDir.resolve("auth.json");
        Files.writeString(authFile, """
                {
                  "OPENAI_API_KEY": "path-test-key"
                }
                """, StandardCharsets.UTF_8);

        aiProperties.setApiKeyPath(authFile.toString());
        aiAssistantService = new AiAssistantServiceImpl(aiProperties, restTemplate, new ObjectMapper());

        String responseBody = """
                {
                  "output_text": "建议价格区间：¥3000 - ¥3300\\n推荐发布价：¥3199"
                }
                """;
        when(restTemplate.exchange(eq(aiProperties.getApiUrl()), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(responseBody));

        AiSuggestionResponse response = aiAssistantService.buildPricingSuggestion(buildPricingDto(), buildSeller(), buildReferenceProducts());

        assertTrue(response.isSuccess());

        ArgumentCaptor<HttpEntity<?>> captor = ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).exchange(eq(aiProperties.getApiUrl()), eq(HttpMethod.POST), captor.capture(), eq(String.class));
        HttpEntity<?> requestEntity = captor.getValue();
        assertEquals("Bearer path-test-key", requestEntity.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void shouldParseTopLevelOutputText() {
        aiProperties.setApiKey("test-key");
        aiAssistantService = new AiAssistantServiceImpl(aiProperties, restTemplate, new ObjectMapper());

        String responseBody = """
                {
                  "output_text": "建议价格区间：¥3000 - ¥3300\\n推荐发布价：¥3199"
                }
                """;
        when(restTemplate.exchange(eq(aiProperties.getApiUrl()), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(responseBody));

        AiSuggestionResponse response = aiAssistantService.buildPricingSuggestion(buildPricingDto(), buildSeller(), buildReferenceProducts());

        assertTrue(response.isSuccess());
        assertEquals("建议价格区间：¥3000 - ¥3300", response.getSummary());
        assertEquals("建议价格区间：¥3000 - ¥3300\n推荐发布价：¥3199", response.getSuggestion());
    }

    @Test
    void shouldFallbackWhenResponsesPayloadIsUnexpected() {
        aiProperties.setApiKey("test-key");
        aiAssistantService = new AiAssistantServiceImpl(aiProperties, restTemplate, new ObjectMapper());

        when(restTemplate.exchange(eq(aiProperties.getApiUrl()), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("{}"));

        AiSuggestionResponse response = aiAssistantService.buildPricingSuggestion(buildPricingDto(), buildSeller(), buildReferenceProducts());

        assertTrue(response.isEnabled());
        assertFalse(response.isSuccess());
        assertEquals("product_pricing", response.getScene());
        assertEquals("AI 定价建议", response.getTitle());
        assertEquals("AI 服务暂不可用，已返回规则估价结果", response.getErrorMessage());
        assertNotNull(response.getSummary());
        assertTrue(response.getSuggestion().contains("建议价格区间"));
        assertTrue(response.getSuggestion().contains("推荐发布价"));
        assertTrue(response.getSuggestion().contains("出售建议"));
        assertNull(response.getRawContent());
    }

    private AiPricingDTO buildPricingDto() {
        AiPricingDTO dto = new AiPricingDTO();
        dto.setTitle("iPad Air 5 64G");
        dto.setDescription("2024年购入，带原装充电器，屏幕无划痕");
        dto.setCategory("数码产品");
        dto.setConditionLevel("几乎全新");
        dto.setOriginalPrice(new BigDecimal("4799.00"));
        return dto;
    }

    private User buildSeller() {
        User seller = new User();
        seller.setCreditScore(108);
        return seller;
    }

    private List<Product> buildReferenceProducts() {
        User seller = new User();
        seller.setCreditScore(110);

        Product product = new Product();
        product.setTitle("iPad Air 5");
        product.setPrice(new BigDecimal("3299.00"));
        product.setCategory("数码产品");
        product.setConditionLevel("几乎全新");
        product.setWantCount(6);
        product.setViewCount(28);
        product.setUser(seller);
        return List.of(product);
    }
}
