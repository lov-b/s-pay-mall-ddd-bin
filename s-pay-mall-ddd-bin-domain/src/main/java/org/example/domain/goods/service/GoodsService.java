package org.example.domain.goods.service;

import org.example.domain.goods.adapter.repository.IGoodsRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @ClassName : GoodsService
 * @Description :
 * @Author : Bingo
 * @Date: 2026/1/21  22:39
 */
@Service
public class GoodsService implements IGoodsService {

    @Resource
    private IGoodsRepository repository;


    /**
     * 修改订单状态为完成 发货状态
     *
     * @param tradeNo
     * @return
     */
    @Override
    public int changeOrderDealDone(String tradeNo) {
        return repository.changeOrderDealDone(tradeNo);
    }
}
