package org.example.api.dto;

import lombok.Data;

/**
 * @ClassName : QueryOrderListRequestDTO
 * @Description :
 * @Author : Bingo
 * @Date: 2026/2/27  12:13
 */
@Data
public class QueryOrderListRequestDTO {
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 分页参数：大于此ID的记录
     */
    private Long lastId;
    /**
     * 每页数量
     */
    private Integer pageSize = 10;
}
