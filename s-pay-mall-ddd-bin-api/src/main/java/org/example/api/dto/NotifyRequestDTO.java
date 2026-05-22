package org.example.api.dto;

import lombok.Data;

import java.util.List;

/**
 * @ClassName : NotifyRequestDTO
 * @Description : 回调请求对象
 * @Author : Bingo
 * @Date: 2026/1/21  22:19
 */
@Data
public class NotifyRequestDTO {

    /** 组队ID */
    private String teamId;
    /** 外部单号 */
    private List<String> outTradeNoList;
}
