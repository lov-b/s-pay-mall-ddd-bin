package org.example.domain.auth.adapter.port;

import java.io.IOException;

/**
 * @ClassName : ILoginPort
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/13  20:22
 */
public interface ILoginPort {
    String createQrCodeTicket() throws IOException;

    String createQrCodeTicket(String sceneStr) throws IOException;

    void sendLoginTemplate(String openId) throws IOException;

}
