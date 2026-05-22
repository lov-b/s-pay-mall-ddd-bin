package org.example.infrastructure.gateway.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName : ProductVO
 * @Description :
 * @Author : Bingo
 * @Date: 2025/11/27  17:15
 */
@Data
public class ProductDTO {
    /**
     * 商品ID
     */
    private String productId;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * 商品描述
     */
    private String productDesc;
    /**
     * 商品价格
     */
    private BigDecimal price;
}
