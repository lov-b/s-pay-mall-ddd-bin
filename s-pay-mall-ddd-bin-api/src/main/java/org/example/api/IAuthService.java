package org.example.api;

import org.example.api.response.Response;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName : IAuthService
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/13  21:58
 */
public interface IAuthService {

    Response<String> weixinQrCodeTicker();

    Response<String> weixinQrCodeTicker(String sceneStr);

    Response<String> checkLogin(String ticket);

    Response<String> checkLogin(String ticket, String sceneStr);

}
