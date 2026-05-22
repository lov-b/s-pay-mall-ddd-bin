package org.example.api;

import org.example.api.dto.*;
import org.example.api.response.Response;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @ClassName : IPayService
 * @Description :
 * @Author : Bingo
 * @Date: 2025/12/19  21:52
 */
public interface IPayService {

    Response<String> createPayOrder(CreatePayRequestDTO createPayRequestDTO);

    /**
     * 拼团结算回调
     *
     * @param requestDTO 请求对象
     * @return 返参，success 成功
     */
    String groupBuyNotify(NotifyRequestDTO requestDTO);

    /**
     * 查询用户订单列表
     *
     * @param requestDTO 请求对象
     * @return 订单列表
     */
    Response<QueryOrderListResponseDTO> queryUserOrderList(QueryOrderListRequestDTO requestDTO);

    /**
     * 用户退单
     *
     * @param requestDTO 请求对象
     * @return 退单结果
     */
    Response<RefundOrderResponseDTO> refundOrder(RefundOrderRequetDTO requestDTO);

    /**
     * 手动回调查询支付宝付款状态
     * @param outTradeNo
     * @return
     */
    Response<String> activePayNotify(String outTradeNo);

}
