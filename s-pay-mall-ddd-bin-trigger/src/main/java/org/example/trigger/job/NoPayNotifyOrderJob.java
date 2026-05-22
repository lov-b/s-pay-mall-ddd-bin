package org.example.trigger.job;

import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.order.service.IOrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName : NoPayNotifyOrderJob
 * @Description : 检测未接收到或未正确处理的支付回调通知
 * @Author : Bingo
 * @Date: 2025/12/2  14:52
 */
@Slf4j
@Component()
public class NoPayNotifyOrderJob {

    @Resource
    private IOrderService orderService;
    @Resource
    private AlipayClient alipayClient;

    @Scheduled(cron = "0/60 * * * * ?")
    public void exec() {
        try {
            log.info("任务；检测未接收到或未正确处理的支付回调通知");
            List<String> orderIds = orderService.queryNoPayNotifyOrder();
            if (null == orderIds || orderIds.isEmpty()) return;

            for (String orderId : orderIds) {
                AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
                AlipayTradeQueryModel bizModel = new AlipayTradeQueryModel();
                bizModel.setOutTradeNo(orderId);
                request.setBizModel(bizModel);

                AlipayTradeQueryResponse rsp = alipayClient.execute(request);
                String code = rsp.getCode();
                log.info(
                        "NoPayNotifyOrderJob - orderId:{} outTradeNo:{} code:{} msg:{} subCode:{} subMsg:{} tradeStatus:{} tradeNo:{} sendPayDate:{}",
                        orderId,
                        bizModel.getOutTradeNo(),
                        rsp.getCode(),
                        rsp.getMsg(),
                        rsp.getSubCode(),
                        rsp.getSubMsg(),
                        rsp.getTradeStatus(),
                        rsp.getTradeNo(),
                        rsp.getSendPayDate()
                );
                // 判断状态码
                if ("10000".equals(code) && "TRADE_SUCCESS".equals(rsp.getTradeStatus())) {
                    orderService.changeOrderPaySuccess(orderId, rsp.getSendPayDate());
                }
            }
        } catch (Exception e) {
            log.error("检测未接收到或未正确处理的支付回调通知失败", e);
        }
    }

}
