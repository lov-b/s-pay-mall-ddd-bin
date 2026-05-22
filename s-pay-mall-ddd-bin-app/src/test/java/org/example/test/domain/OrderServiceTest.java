package org.example.test.domain;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.order.model.entity.PayOrderEntity;
import org.example.domain.order.model.entity.ShopCartEntity;
import org.example.domain.order.model.valobj.MarketTypeVO;
import org.example.domain.order.service.IOrderService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @ClassName : OrderServiceTest
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/19  16:31
 */

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class OrderServiceTest {

    @Resource
    private IOrderService orderService;

    @Test
    public void test_createOrder() throws Exception {
        ShopCartEntity shopCartEntity = new ShopCartEntity();
        shopCartEntity.setUserId("bin02");
        shopCartEntity.setProductId("9890001");
        shopCartEntity.setTeamId(null);
        shopCartEntity.setActivityId(100123L);
        shopCartEntity.setMarketTypeVO(MarketTypeVO.GROUP_BUY_MARKET);

        PayOrderEntity payOrderEntity = orderService.createPayOrder(shopCartEntity);
        log.info("请求参数“{}", JSON.toJSONString(shopCartEntity));
        log.info("测试结果“{}", JSON.toJSONString(payOrderEntity));
    }

    @Test
    public void test_createOrder_team() throws Exception {
        ShopCartEntity shopCartEntity = new ShopCartEntity();
        shopCartEntity.setUserId("bingo");
        shopCartEntity.setProductId("9890001");
        shopCartEntity.setTeamId("80925041");
        shopCartEntity.setActivityId(100123L);
        shopCartEntity.setMarketTypeVO(MarketTypeVO.GROUP_BUY_MARKET);

        PayOrderEntity payOrderEntity = orderService.createPayOrder(shopCartEntity);
        log.info("请求参数“{}", JSON.toJSONString(shopCartEntity));
        log.info("测试结果“{}", JSON.toJSONString(payOrderEntity));
    }

}
