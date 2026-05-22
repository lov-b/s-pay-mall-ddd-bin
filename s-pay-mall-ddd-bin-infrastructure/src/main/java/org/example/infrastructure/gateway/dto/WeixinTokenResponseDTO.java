package org.example.infrastructure.gateway.dto;

import lombok.Data;

/**
 * @author
 * @description 获取 Access token DTO 对象
 * @create
 */
@Data
public class WeixinTokenResponseDTO {

    private String access_token;
    private int expires_in;
    private String errcode;
    private String errmsg;

}
