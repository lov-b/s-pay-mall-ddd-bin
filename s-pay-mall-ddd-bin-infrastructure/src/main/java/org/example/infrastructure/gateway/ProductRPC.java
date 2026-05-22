package org.example.infrastructure.gateway;

import lombok.extern.slf4j.Slf4j;
import org.example.infrastructure.gateway.dto.ProductDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @ClassName : ProductRPC
 * @Description :
 * @Author : Bingo
 * @Date: 2025/11/27  17:14
 */
@Slf4j
@Service
public class ProductRPC {

    public ProductDTO queryProductByProductId(String productId) {
        log.info("ProductRPC - queryProductByProductId - productId:{}", productId);
        ProductDTO productDTO = new ProductDTO();
        productDTO.setProductId(productId);
        productDTO.setProductName("MyBatisBook");
        productDTO.setProductDesc("MyBatisBook");
        productDTO.setPrice(new BigDecimal("100"));
        return productDTO;
    }
}
