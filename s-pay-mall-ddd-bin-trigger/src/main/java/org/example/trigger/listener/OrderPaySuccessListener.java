package org.example.trigger.listener;

import com.alibaba.fastjson.JSON;
import com.google.common.eventbus.Subscribe;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.goods.service.IGoodsService;
import org.example.domain.order.adapter.event.PaySuccessMessageEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName : OrderPaySuccessListener
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/21  21:35
 */
@Slf4j
@Component
public class OrderPaySuccessListener {

    @Resource
    private IGoodsService goodsService;

    @Subscribe
    public void handleEvent(String paySuccessMessageJson) {
        log.info("收到支付成功消息 {}", paySuccessMessageJson);
        PaySuccessMessageEvent.PaySuccessMessage paySuccessMessage = JSON.parseObject(paySuccessMessageJson, PaySuccessMessageEvent.PaySuccessMessage.class);
        log.info("模拟发货（如；发货、充值、开户员、返利），单号:{}", paySuccessMessage.getTradeNo());
        int changeStatus = goodsService.changeOrderDealDone(paySuccessMessage.getTradeNo());
        log.info("OrderPaySuccessListener - 更新状态 - changeStatus,{}", changeStatus);
    }

}
