package org.example.domain.auth.service;

import com.google.common.cache.Cache;
import org.apache.commons.lang3.StringUtils;
import org.example.domain.auth.adapter.port.ILoginPort;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * @ClassName : WeixinLoginService
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/12  21:28
 */
@Service
public class WeixinLoginService implements ILoginService {

    @Resource
    private ILoginPort loginPort;

    @Resource
    private Cache<String, String> openidToken;

    @Override
    public String createQrCodeTicket() throws Exception {
        return loginPort.createQrCodeTicket();
    }

    @Override
    public String createQrCodeTicket(String sceneStr) throws Exception {
        String ticket = loginPort.createQrCodeTicket(sceneStr);
        // 保存浏览器指纹信息和ticket映射关系
        openidToken.put(sceneStr, ticket);
        return ticket;
    }

    @Override
    public String checkLogin(String ticket) {
        return openidToken.getIfPresent(ticket);
    }

    @Override
    public String checkLogin(String ticket, String sceneStr) {
        // 检查浏览器指纹信息和ticket映射关系，如果ticket伪造，不一致，则拒绝返回token
        String cacheTicket = openidToken.getIfPresent(sceneStr);
        if (StringUtils.isBlank(cacheTicket) || !cacheTicket.equals(ticket)) return null;
        return checkLogin(ticket);
    }

    @Override
    public void saveLoginState(String ticket, String openId) throws IOException {
        // 保存登录信息
        openidToken.put(ticket, openId);
        // 发送模板消息
        loginPort.sendLoginTemplate(openId);
    }
}
