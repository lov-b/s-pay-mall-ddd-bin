package org.example.infrastructure.adapter.repository;

import com.alibaba.fastjson.JSON;
import com.google.common.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.order.adapter.event.PaySuccessMessageEvent;
import org.example.domain.order.adapter.repository.IOrderRepository;
import org.example.domain.order.model.aggregate.CreateOrderAggregate;
import org.example.domain.order.model.entity.OrderEntity;
import org.example.domain.order.model.entity.PayOrderEntity;
import org.example.domain.order.model.entity.ProductEntity;
import org.example.domain.order.model.entity.ShopCartEntity;
import org.example.domain.order.model.valobj.MarketTypeVO;
import org.example.domain.order.model.valobj.OrderStatusVO;
import org.example.infrastructure.dao.IOrderDao;
import org.example.infrastructure.dao.po.PayOrder;
import org.example.infrastructure.event.EventPublisher;
import org.example.types.event.BaseEvent;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @ClassName : OrderReposity
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/19  15:57
 */
@Slf4j
@Repository
public class OrderReposity implements IOrderRepository {

    @Resource
    private IOrderDao orderDao;

    @Resource
    private PaySuccessMessageEvent paySuccessMessageEvent;

    @Resource
    private EventBus eventBusListener;

    @Resource
    private EventPublisher eventPublisher;

    @Override
    public void doSaveOrder(CreateOrderAggregate orderAggregate) {
        String userId = orderAggregate.getUserId();
        ProductEntity productEntity = orderAggregate.getProductEntity();
        OrderEntity orderEntity = orderAggregate.getOrderEntity();  //传参用Order对象

        //  放在持久化Order对象中 先保存没有营销的数据
        PayOrder order = new PayOrder();
        order.setUserId(userId);
        order.setProductId(productEntity.getProductId());
        order.setProductName(productEntity.getProductName());
        order.setOrderId(orderEntity.getOrderId());
        order.setOrderTime(orderEntity.getOrderTime());
        order.setTotalAmount(productEntity.getPrice());
        order.setMarketType(MarketTypeVO.NO_MARKET.getCode());
        order.setMarketDeductionAmount(BigDecimal.ZERO);
        order.setPayAmount(productEntity.getPrice());
        order.setStatus(orderEntity.getOrderStatusVO().getCode());
        log.info("OrderReposity - doSaveOrder - order: {}", order);

        orderDao.insert(order);
    }

    @Override
    public OrderEntity queryUnPayOrder(ShopCartEntity shopCartEntity) {
        //1、封装参数
        PayOrder orderReq = new PayOrder();
        orderReq.setUserId(shopCartEntity.getUserId());
        orderReq.setProductId(shopCartEntity.getProductId());

        //2、查询到订单
        PayOrder order = orderDao.queryUnPayOrder(orderReq);
        if (order == null) {    // 未查询到已有订单
            return null;
        }

        //3、返回结果
        return OrderEntity.builder()
                .id(order.getId())
                .productId(order.getProductId())
                .productName(order.getProductName())
                .orderId(order.getOrderId())
                .orderStatusVO(OrderStatusVO.valueOf(order.getStatus()))
                .orderTime(order.getOrderTime())
                .totalAmount(order.getTotalAmount())
                .payUrl(order.getPayUrl())
                .marketType(order.getMarketType())
                .marketDeductionAmount(order.getMarketDeductionAmount())
                .payAmount(order.getPayAmount())
                .build();
    }

    @Override
    public void updateOrderPayInfo(PayOrderEntity payOrderEntity) {
        PayOrder orderReq = PayOrder.builder()
                .userId(payOrderEntity.getUserId())
                .orderId(payOrderEntity.getOrderId())
                .status(payOrderEntity.getOrderStatus().getCode())
                .payUrl(payOrderEntity.getPayUrl())
                .marketType(payOrderEntity.getMarketType())
                .marketDeductionAmount(payOrderEntity.getMarketDeductionAmount())
                .payAmount(payOrderEntity.getPayAmount())
                .build();
        orderDao.updateOrderPayInfo(orderReq);
    }

    @Override
    public void changeOrderPaySuccess(String orderId, Date payTime) {
        PayOrder payOrderReq = new PayOrder();
        payOrderReq.setOrderId(orderId);
        payOrderReq.setStatus(OrderStatusVO.PAY_SUCCESS.getCode());
        payOrderReq.setPayTime(payTime);
        orderDao.changeOrderPaySuccess(payOrderReq);

        BaseEvent.EventMessage<PaySuccessMessageEvent.PaySuccessMessage> paySuccessMessageEventMessage = paySuccessMessageEvent.buildEventMessage(PaySuccessMessageEvent.PaySuccessMessage.builder()
                .tradeNo(orderId).build());
        PaySuccessMessageEvent.PaySuccessMessage paySuccessMessage = paySuccessMessageEventMessage.getData();

//        eventBusListener.post(JSON.toJSONString(paySuccessMessage));

        eventPublisher.publish(paySuccessMessageEvent.topic(), JSON.toJSONString(paySuccessMessage));
    }

    @Override
    public List<String> queryNoPayNotifyOrder() {
        return orderDao.queryNoPayNotifyOrder();
    }

    @Override
    public List<String> queryTimeoutCloseOrderList() {
        return orderDao.queryTimeoutCloseOrderList();
    }

    @Override
    public boolean changeOrderClose(String orderId) {
        return orderDao.changeOrderClose(orderId);
    }

    @Override
    public OrderEntity queryOrderByOrderId(String orderId) {
        PayOrder payOrder = orderDao.queryOrderByOrderId(orderId);
        if (null == payOrder) {
            return null;
        }
        return OrderEntity.builder()
                .id(payOrder.getId())
                .userId(payOrder.getUserId())
                .productId(payOrder.getProductId())
                .productName(payOrder.getProductName())
                .orderId(payOrder.getOrderId())
                .orderTime(payOrder.getOrderTime())
                .totalAmount(payOrder.getTotalAmount())
                .payUrl(payOrder.getPayUrl())
                .marketType(payOrder.getMarketType())
                .marketDeductionAmount(payOrder.getMarketDeductionAmount())
                .payAmount(payOrder.getPayAmount())
                .build();
    }

    @Override
    public void changeMarketOrderPaySuccess(String orderId, Date payTime) {
        PayOrder payOrderReq = new PayOrder();
        payOrderReq.setOrderId(orderId);
        payOrderReq.setStatus(OrderStatusVO.PAY_SUCCESS.getCode());
        payOrderReq.setPayTime(payTime);
        orderDao.changeOrderPaySuccess(payOrderReq);
    }

    @Override
    public void changeOrderMarketSettlement(List<String> outTradeNoList) {

        //结算拼团中的每一笔订单
        orderDao.changeOrderMarketSettlement(outTradeNoList);

        //每笔订单都推送支付成功消息, mq收到消息可以模拟发货
        outTradeNoList.forEach(outTradeNo -> {
            BaseEvent.EventMessage<PaySuccessMessageEvent.PaySuccessMessage> paySuccessMessageEventMessage =
                    paySuccessMessageEvent.buildEventMessage(
                            PaySuccessMessageEvent.PaySuccessMessage.builder()
                                    .tradeNo(outTradeNo)
                                    .build());
            PaySuccessMessageEvent.PaySuccessMessage paySuccessMessage = paySuccessMessageEventMessage.getData();

//            eventBusListener.post(JSON.toJSONString(paySuccessMessage));

            eventPublisher.publish(paySuccessMessageEvent.topic(), JSON.toJSONString(paySuccessMessage));

        });
    }

    @Override
    public List<OrderEntity> queryUserOrderList(String userId, Long lastId, int pageSize) {

        List<PayOrder> payOrderList = orderDao.queryUserOrderList(userId, lastId, pageSize);
        if (null == payOrderList || 0 == payOrderList.size()) {
            return new ArrayList<>();
        }

        return payOrderList.stream().map(payOrder -> {
            OrderEntity orderEntity = new OrderEntity();
            orderEntity.setId(payOrder.getId());
            orderEntity.setUserId(payOrder.getUserId());
            orderEntity.setProductId(payOrder.getProductId());
            orderEntity.setProductName(payOrder.getProductName());
            orderEntity.setOrderId(payOrder.getOrderId());
            orderEntity.setOrderTime(payOrder.getOrderTime());
            orderEntity.setTotalAmount(payOrder.getTotalAmount());
            orderEntity.setOrderStatusVO(OrderStatusVO.valueOf(payOrder.getStatus()));
            orderEntity.setPayUrl(payOrder.getPayUrl());
            orderEntity.setMarketType(payOrder.getMarketType());
            orderEntity.setMarketDeductionAmount(payOrder.getMarketDeductionAmount());
            orderEntity.setPayAmount(payOrder.getPayAmount());
            orderEntity.setPayTime(payOrder.getPayTime());
            return orderEntity;
        }).collect(Collectors.toList());
    }

    @Override
    public OrderEntity queryOrderByUserIdAndOrderId(String userId, String orderId) {
        PayOrder payOrder = orderDao.queryOrderByUserIdAndOrderId(userId, orderId);
        if (null == payOrder) return null;

        return OrderEntity.builder()
                .id(payOrder.getId())
                .userId(payOrder.getUserId())
                .productId(payOrder.getProductId())
                .productName(payOrder.getProductName())
                .orderId(payOrder.getOrderId())
                .orderTime(payOrder.getOrderTime())
                .orderStatusVO(OrderStatusVO.valueOf(payOrder.getStatus()))
                .totalAmount(payOrder.getTotalAmount())
                .payUrl(payOrder.getPayUrl())
                .marketType(payOrder.getMarketType())
                .marketDeductionAmount(payOrder.getMarketDeductionAmount())
                .payAmount(payOrder.getPayAmount())
                .payTime(payOrder.getPayTime())
                .build();
    }

    @Override
    public boolean refundOrder(String userId, String orderId) {
        return orderDao.refundOrder(userId, orderId);
    }

    /**
     * 更新订单状态为 - 等待退单
     *
     * @param userId
     * @param orderId
     * @return
     */
    @Override
    public boolean refundMarketOrder(String userId, String orderId) {
        return orderDao.refundMarketOrder(userId, orderId);
    }
}
