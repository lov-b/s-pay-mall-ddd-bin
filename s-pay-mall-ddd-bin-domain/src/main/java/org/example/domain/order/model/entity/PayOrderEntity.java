package org.example.domain.order.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.domain.order.model.valobj.OrderStatusVO;
import org.example.types.common.Constants;

import java.math.BigDecimal;

/**
 * @ClassName : PayOrderEntity
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/18  21:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayOrderEntity {

    private String userId;
    private String orderId;
    private String payUrl;  // 支付链接
    private OrderStatusVO orderStatus;  // 订单状态

    // 营销类型；0无营销、1拼团营销
    private Integer marketType;
    // 营销金额；优惠金额
    private BigDecimal marketDeductionAmount;
    // 支付金额
    private BigDecimal payAmount;

}
