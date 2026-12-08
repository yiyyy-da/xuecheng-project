package com.xuecheng.orders.model.dto;

import lombok.Data;
import lombok.ToString;

/**
 * @description 机构订单明细查询条件
 */
@Data
@ToString
public class QueryOrderParamsDto {

    /**
     * 交易开始时间，yyyy-MM-dd HH:mm:ss
     */
    private String orderStart;

    /**
     * 交易结束时间，yyyy-MM-dd HH:mm:ss
     */
    private String orderEnd;

    /**
     * 课程名称，模糊查询
     */
    private String courseName;

    /**
     * 交易状态，600001未支付/600002支付成功
     */
    private String status;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 学员用户id
     */
    private String userId;

}
