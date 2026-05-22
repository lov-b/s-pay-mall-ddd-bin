package org.example.trigger.listener;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.example.api.dto.NotifyRequestDTO;
import org.example.domain.order.adapter.event.PaySuccessMessageEvent;
import org.example.domain.order.service.IOrderService;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName : TeamSuccessTopicListener
 * @Description : 组队成功消息接收
 * @Author : Bingo
 * @Date: 2026/2/3  14:58
 */
@Slf4j
@Component
public class TeamSuccessTopicListener {

    @Resource
    private IOrderService orderService;

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(value = "${spring.rabbitmq.config.consumer.topic_team_success.queue}"),
                    exchange = @Exchange(value = "${spring.rabbitmq.config.consumer.topic_team_success.exchange}", type = ExchangeTypes.TOPIC),
                    key = "${spring.rabbitmq.config.consumer.topic_team_success.routing_key}"
            )
    )
    public void listener(String message) {
        try {
            log.info("拼团组队消息接收成功，message:{}", message);
            NotifyRequestDTO notifyRequestDTO = JSON.parseObject(message, NotifyRequestDTO.class);
            orderService.changeOrderMarketSettlement(notifyRequestDTO.getOutTradeNoList());
        } catch (Exception e) {
            log.error("收到支付成功消息失败 {}", message, e);
            throw e;
        }
    }
}
