package org.example.api.dto;

import lombok.Data;

/**
 * @ClassName : RefundOrderRequetDTO
 * @Description : 退单请求体 - 拼团系统发送
 * @Author : Bingo
 * @@Date: 2026/2/27  14:50
 */
@Data
public class RefundOrderRequetDTO {

    /** 用户ID */
    private String userId;

    /** 订单号 */
    private String orderId;

}
