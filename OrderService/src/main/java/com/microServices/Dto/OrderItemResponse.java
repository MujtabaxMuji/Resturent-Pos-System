package com.microServices.Dto;

import lombok.*;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemResponse {
    private long id;
    private long productId;
    private String productName;
    private BigDecimal price;
    private int quantity;
}