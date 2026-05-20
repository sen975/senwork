package com.campustrade.controller;

import com.campustrade.common.Result;
import com.campustrade.component.CurrentUserResolver;
import com.campustrade.dto.AiChatRequestDTO;
import com.campustrade.dto.AiChatResponseDTO;
import com.campustrade.dto.AiPricingDTO;
import com.campustrade.dto.AiSuggestionResponse;
import com.campustrade.entity.Product;
import com.campustrade.entity.User;
import com.campustrade.service.AiAssistantService;
import com.campustrade.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "AI 客服")
@RestController
@RequestMapping("/api/ai/customer-service")
public class AiCustomerServiceController {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CurrentUserResolver currentUserResolver;

    @Operation(summary = "生成商品价格建议")
    @PostMapping("/pricing")
    public Result<AiSuggestionResponse> buildPricingSuggestion(@Valid @RequestBody AiPricingDTO dto,
                                                               @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        List<Product> referenceProducts = productService.listAiReferenceProducts(
                dto.getTitle(), dto.getCategory(), dto.getConditionLevel(), 5);
        AiSuggestionResponse suggestion = aiAssistantService.buildPricingSuggestion(dto, user, referenceProducts);
        return Result.success(suggestion);
    }

    @Operation(summary = "AI 推荐站内商品")
    @PostMapping("/chat")
    public Result<AiChatResponseDTO> recommendProducts(@Valid @RequestBody AiChatRequestDTO dto,
                                                       @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUserResolver.requireUser(userDetails);
        List<Product> candidateProducts = productService.listAiReferenceProducts(
                dto.getMessage(), dto.getCategory(), dto.getConditionLevel(), dto.getLimit());
        AiChatResponseDTO response = aiAssistantService.recommendProducts(dto, user, candidateProducts);
        return Result.success(response);
    }
}
