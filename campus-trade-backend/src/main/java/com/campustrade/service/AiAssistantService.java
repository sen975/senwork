package com.campustrade.service;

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

import java.util.List;

public interface AiAssistantService {

    AiSuggestionResponse buildPricingSuggestion(AiPricingDTO dto, User seller, List<Product> referenceProducts);

    AiProductAuditDecisionDTO reviewProduct(Product product, User seller);

    AiReportDecisionDTO reviewOrderReport(Report report, Order order, User reporter, User reportedUser);

    AiChatResponseDTO recommendProducts(AiChatRequestDTO dto, User user, List<Product> candidateProducts);
}
