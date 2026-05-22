package org.example.api.dto;

import lombok.Data;

/**
 * @ClassName : RefundOrderResponseDTO
 * @Description :
 * @Author : Bingo
 * @Date: 2026/2/27  14:50
 */
@Data
public class RefundOrderResponseDTO {

    /** 退单是否成功 */
    private Boolean success;

    /** 退单消息 */
    private String message;

    /** 订单号 */
    private String orderId;

}
