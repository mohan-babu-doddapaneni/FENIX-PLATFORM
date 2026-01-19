package com.fenix.platform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fenix.platform.dto.request.OrderCreateRequest;
import com.fenix.platform.dto.response.OrderResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import com.fenix.platform.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for OrderController.
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    @DisplayName("POST /orders - Should create order successfully")
    void shouldCreateOrderSuccessfully() throws Exception {
        // Given
        UUID orgId = UUID.randomUUID();
        UUID websiteId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        OrderCreateRequest request = OrderCreateRequest.builder()
                .orgId(orgId)
                .websiteId(websiteId)
                .externalOrderId("ORD-001")
                .externalOrderNumber("1001")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PENDING)
                .fulfillmentStatus(FulfillmentOverallStatus.UNFULFILLED)
                .orderTotal(BigDecimal.valueOf(99.99))
                .currency("USD")
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(orderId)
                .orgId(orgId)
                .websiteId(websiteId)
                .externalOrderId("ORD-001")
                .externalOrderNumber("1001")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PENDING)
                .fulfillmentStatus(FulfillmentOverallStatus.UNFULFILLED)
                .orderTotal(BigDecimal.valueOf(99.99))
                .currency("USD")
                .ingestedAt(Instant.now())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(orderService.create(any(OrderCreateRequest.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.externalOrderId").value("ORD-001"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    @DisplayName("GET /orders/{orderId} - Should get order by ID")
    void shouldGetOrderById() throws Exception {
        // Given
        UUID orderId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID websiteId = UUID.randomUUID();

        OrderResponse response = OrderResponse.builder()
                .id(orderId)
                .orgId(orgId)
                .websiteId(websiteId)
                .externalOrderId("ORD-001")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PAID)
                .fulfillmentStatus(FulfillmentOverallStatus.FULFILLED)
                .orderTotal(BigDecimal.valueOf(150.00))
                .currency("USD")
                .ingestedAt(Instant.now())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(orderService.getById(orderId)).thenReturn(response);

        // When/Then
        mockMvc.perform(get("/orders/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.externalOrderId").value("ORD-001"));
    }

    @Test
    @DisplayName("GET /orders - Should search orders with filters")
    void shouldSearchOrdersWithFilters() throws Exception {
        // Given
        UUID orgId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID websiteId = UUID.randomUUID();

        OrderResponse order = OrderResponse.builder()
                .id(orderId)
                .orgId(orgId)
                .websiteId(websiteId)
                .externalOrderId("ORD-001")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PENDING)
                .fulfillmentStatus(FulfillmentOverallStatus.UNFULFILLED)
                .orderTotal(BigDecimal.valueOf(99.99))
                .ingestedAt(Instant.now())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        PagedResponse<OrderResponse> pagedResponse = PagedResponse.<OrderResponse>builder()
                .data(List.of(order))
                .page(0)
                .size(50)
                .totalElements(1)
                .totalPages(1)
                .hasNext(false)
                .build();

        when(orderService.search(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(pagedResponse);

        // When/Then
        mockMvc.perform(get("/orders")
                        .param("orgId", orgId.toString())
                        .param("status", "CREATED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("DELETE /orders/{orderId} - Should delete order")
    void shouldDeleteOrder() throws Exception {
        // Given
        UUID orderId = UUID.randomUUID();

        // When/Then
        mockMvc.perform(delete("/orders/{orderId}", orderId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /orders - Should return 400 for invalid request")
    void shouldReturn400ForInvalidRequest() throws Exception {
        // Given - Missing required fields
        OrderCreateRequest request = OrderCreateRequest.builder()
                .externalOrderId("ORD-001")
                // Missing orgId and websiteId
                .build();

        // When/Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
