package org.example.domain.auth.service;

import java.io.IOException;

/**
 * @ClassName : ILoginService
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/12  21:27
 */
public interface ILoginService {

    String createQrCodeTicket() throws Exception;

    String createQrCodeTicket(String sceneStr) throws Exception;

    String checkLogin(String ticket);

    String checkLogin(String ticket, String sceneStr);

    void saveLoginState(String ticket, String openId) throws IOException;

}
