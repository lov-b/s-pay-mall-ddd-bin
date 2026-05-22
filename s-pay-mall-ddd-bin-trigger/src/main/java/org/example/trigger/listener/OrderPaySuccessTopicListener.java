package org.example.trigger.listener;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.goods.service.IGoodsService;
import org.example.domain.order.adapter.event.PaySuccessMessageEvent;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName : OrderPaySuccessTopicListener
 * @Description :
 * @Author : Bingo
 * @Date: 2026/2/2  20:57
 */
@Slf4j
@Component
public class OrderPaySuccessTopicListener {

    @Resource
    private IGoodsService goodsService;

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(value = "${spring.rabbitmq.config.consumer.topic_order_pay_success.queue}"),
                    exchange = @Exchange(value = "${spring.rabbitmq.config.consumer.topic_order_pay_success.exchange}", type = ExchangeTypes.TOPIC),
                    key = "${spring.rabbitmq.config.consumer.topic_order_pay_success.routing_key}"
            )
    )
    public void listener(String message) {
        try {
            log.info("收到支付成功消息 {}", message);
            PaySuccessMessageEvent.PaySuccessMessage paySuccessMessage = JSON.parseObject(message, PaySuccessMessageEvent.PaySuccessMessage.class);
            log.info("模拟发货（如；发货、充值、开户员、返利），单号:{}", paySuccessMessage.getTradeNo());
            int changeStatus = goodsService.changeOrderDealDone(paySuccessMessage.getTradeNo());
            log.info("OrderPaySuccessListener - 更新状态 - changeStatus,{}", changeStatus);
        } catch (Exception e) {
            log.error("收到支付成功消息失败 {}", message, e);
            throw e;
        }
    }

}
