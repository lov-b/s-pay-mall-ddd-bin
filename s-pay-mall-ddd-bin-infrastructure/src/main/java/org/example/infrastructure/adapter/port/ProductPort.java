package org.example.infrastructure.adapter.port;


import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.order.adapter.port.IProductPort;
import org.example.domain.order.model.entity.MarketPayDiscountEntity;
import org.example.domain.order.model.entity.ProductEntity;
import org.example.infrastructure.gateway.IGroupBuyMarketService;
import org.example.infrastructure.gateway.ProductRPC;
import org.example.infrastructure.gateway.dto.*;
import org.example.infrastructure.gateway.response.Response;
import org.example.types.exception.AppException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import retrofit2.Call;

import java.io.IOException;
import java.util.Date;

/**
 * @ClassName : ProductPort
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/19  15:29
 */
@Slf4j
@Component
public class ProductPort implements IProductPort {

    //注入拼团服务所需的入参
    @Value("${app.config.group-buy-market.source}")
    private String source;
    @Value("${app.config.group-buy-market.channel}")
    private String channel;
    @Value("${app.config.group-buy-market.notify-url}")
    private String notifyUrl;
    @Value("${app.config.group-buy-market.notify-type}")
    private String notifyType;

    private final ProductRPC productRPC;
    private final IGroupBuyMarketService groupBuyMarketService;

    public ProductPort(ProductRPC productRPC, IGroupBuyMarketService groupBuyMarketService) {
        this.productRPC = productRPC;
        this.groupBuyMarketService = groupBuyMarketService;
    }


    /**
     * 通过商品ID查询商品信息
     *
     * @param productId
     * @return
     */
    @Override
    public ProductEntity queryProductByProductId(String productId) {
        //查询得到商品传输对象
        ProductDTO productDTO = productRPC.queryProductByProductId(productId);

        //转为商品实体返回
        return ProductEntity.builder().productId(productDTO.getProductId()).productName(productDTO.getProductName())
                .productDesc(productDTO.getProductDesc()).price(productDTO.getPrice()).build();
    }

    /**
     * 实现商品锁单，返回商品的优惠价格等
     *
     * @param userId
     * @param teamId
     * @param activityId
     * @param productId
     * @param orderId
     * @return
     */
    @Override
    public MarketPayDiscountEntity lockMarketPayOrder(String userId, String teamId, Long activityId, String productId, String orderId) {

        log.info("ProductPort - lockMarketPayOrder: userId:{},teamId:{},activityId:{},productId：{}，orderId：{}", userId, teamId, activityId, productId, orderId);

        // 拼团服务请求参数
        LockMarketPayOrderRequestDTO requestDTO = new LockMarketPayOrderRequestDTO();
        requestDTO.setUserId(userId);
        requestDTO.setTeamId(teamId);
        requestDTO.setGoodsId(productId);
        requestDTO.setActivityId(activityId);
        requestDTO.setSource(source);
        requestDTO.setChannel(channel);
        requestDTO.setOutTradeNo(orderId);
        if (notifyType.equals("mq")) {
            requestDTO.setNotifyMQ();
        } else {
            requestDTO.setNotifyUrl(notifyUrl);
        }


        try {
            Call<Response<LockMarketPayOrderResponseDTO>> call = groupBuyMarketService.lockMarketPayOrder(requestDTO);
            Response<LockMarketPayOrderResponseDTO> response = call.execute().body();
            log.info("营销锁单{} requestDTO:{} responseDTO:{}", userId, JSON.toJSONString(requestDTO), JSON.toJSONString(response));
            // 拼团系统回复为空
            if (null == response) {
                log.info("ProductPort - lockMarketPayOrder: null == response");
                return null;
            }
            // 状态码有效性
            if (!"0000".equals(response.getCode())) {
                throw new AppException(response.getCode(), response.getInfo());
            }
            //返回拼团返回的对象 转换对象
            log.info("ProductPort - lockMarketPayOrder: response：{}", JSON.toJSONString(response));
            LockMarketPayOrderResponseDTO responseDTO = response.getData();
            return MarketPayDiscountEntity.builder().originalPrice(responseDTO.getOriginalPrice())
                    .deductionPrice(responseDTO.getDeductionPrice()).payPrice(responseDTO.getPayPrice()).build();
        } catch (Exception e) {
            log.error("营销锁单失败{}", userId, e);
            return null;
        }

    }

    @Override
    public void settlementMarketPayOrder(String userId, String orderId, Date orderTime) {
        SettlementMarketPayOrderRequestDTO requestDTO = new SettlementMarketPayOrderRequestDTO();
        requestDTO.setUserId(userId);
        requestDTO.setOutTradeNo(orderId);
        requestDTO.setOutTradeTime(orderTime);
        requestDTO.setChannel(channel);
        requestDTO.setSource(source);

        try {
            Call<Response<SettlementMarketPayOrderResponseDTO>> call = groupBuyMarketService.settlementMarketPayOrder(requestDTO);
            Response<SettlementMarketPayOrderResponseDTO> response = call.execute().body();
            log.info("营销结算{} requestDTO:{} responseDTO:{}", userId, JSON.toJSONString(requestDTO), JSON.toJSONString(response));

            if (null == response) {
                return;
            }

            //异常判断
            if (!"0000".equals(response.getCode())) {
                throw new AppException(response.getCode(), response.getInfo());
            }

        } catch (Exception e) {
            log.error("营销结算失败{}", userId, e);
        }
    }

    /**
     * 拼团系统 - 组队退单
     * @param userId
     * @param orderId
     */
    @Override
    public void refundMarketPayOrder(String userId, String orderId) {
        RefundMarketPayOrderRequestDTO requestDTO = new RefundMarketPayOrderRequestDTO();
        requestDTO.setUserId(userId);
        requestDTO.setOutTradeNo(orderId);
        requestDTO.setChannel(channel);
        requestDTO.setSource(source);

        try {
            // 调用拼团系统-执行拼团退单
            Call<Response<RefundMarketPayOrderResponseDTO>> call = groupBuyMarketService.refundMarketPayOrder(requestDTO);

            Response<RefundMarketPayOrderResponseDTO> response = call.execute().body();
            log.info("营销退单{} requestDTO:{} responseDTO:{}", userId, JSON.toJSONString(requestDTO), JSON.toJSONString(response));
            if (null == response) return;

            // 非0000 - 异常判断
            if (!"0000".equals(response.getCode())) {
                throw new AppException(response.getCode(), response.getInfo());
            }
        } catch (Exception e) {
            log.error("营销退单失败{}", userId, e);
        }

    }
}
