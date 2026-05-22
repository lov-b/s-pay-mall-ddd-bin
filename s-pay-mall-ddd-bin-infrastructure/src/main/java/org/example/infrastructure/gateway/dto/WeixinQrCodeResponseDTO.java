package org.example.infrastructure.gateway.dto;

import lombok.Data;

/**
 * @author
 * @description 获取微信登录二维码响应对象
 * @create
 */
@Data
public class WeixinQrCodeResponseDTO {

    private String ticket;
    private Long expire_seconds;
    private String url;

}
