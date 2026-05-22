package org.example.infrastructure.adapter.repository;

import org.example.domain.goods.adapter.repository.IGoodsRepository;
import org.example.infrastructure.dao.IOrderDao;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * @ClassName : GoodsRepository
 * @Description :
 * @Author : Bingo
 * @Date: 2026/1/21  22:42
 */
@Repository
public class GoodsRepository implements IGoodsRepository {

    @Resource
    private IOrderDao orderDao;

    @Override
    public int changeOrderDealDone(String orderId) {
        return orderDao.changeOrderDealDone(orderId);
    }
}
