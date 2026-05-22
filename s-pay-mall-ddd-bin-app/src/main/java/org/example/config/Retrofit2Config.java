package org.example.config;

import lombok.extern.slf4j.Slf4j;
import org.example.infrastructure.gateway.IGroupBuyMarketService;
import org.example.infrastructure.gateway.IWeixinApiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

/**
 * @ClassName : Retrofit2Config
 * @Description : 实例化接口 Spring Boot 配置类 使用 Retrofit2 将远程 HTTP 接口实例化为 Spring 容器中的 Bean，方便在项目中通过接口方式调用外部服务
 * @Author : Bingo
 * @Date: 2025/11/25  10:18
 */
@Slf4j
@Configuration
public class Retrofit2Config {

    // 通过yml字段读取拼团系统的url
    @Value("${app.config.group-buy-market.api-url}")
    private String groupBuyMarketApiUrl;

    /**
     * 注入微信api
     *
     * @return
     */
    @Bean
    public IWeixinApiService weixinApiService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.weixin.qq.com")
                .addConverterFactory(JacksonConverterFactory.create()).build();

        return retrofit.create(IWeixinApiService.class);
    }

    /**
     * 注入拼团api
     *
     * @return
     */
    @Bean
    public IGroupBuyMarketService groupBuyMarketService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(groupBuyMarketApiUrl)
                .addConverterFactory(JacksonConverterFactory.create()).build();

        return retrofit.create(IGroupBuyMarketService.class);
    }

}
