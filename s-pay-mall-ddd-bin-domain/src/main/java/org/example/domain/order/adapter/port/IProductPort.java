package org.example.domain.order.adapter.port;

import org.example.domain.order.model.entity.MarketPayDiscountEntity;
import org.example.domain.order.model.entity.ProductEntity;

import java.io.IOException;
import java.util.Date;

/**
 * @ClassName : IProductPort
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/18  21:26
 */
public interface IProductPort {


    ProductEntity queryProductByProductId(String productId);

    MarketPayDiscountEntity lockMarketPayOrder(String userId, String teamId, Long activityId, String productId, String orderId);

    void settlementMarketPayOrder(String userId, String orderId, Date orderTime);

    void refundMarketPayOrder(String userId, String orderId);
}
