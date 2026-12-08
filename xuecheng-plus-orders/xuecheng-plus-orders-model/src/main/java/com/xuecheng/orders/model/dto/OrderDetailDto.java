package com.xuecheng.orders.model.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @description 机构订单明细
 */
@Data
@ToString
public class OrderDetailDto {

    /**
     * 订单号（雪花id，前端JS无法表示超过2^53的整数，必须以字符串传输）
     */
    private String orderNo;

    /**
     * 交易时间
     */
    private LocalDateTime createDate;

    /**
     * 学员用户id
     */
    private String userId;

    /**
     * 课程名称
     */
    private String coursePubName;

    /**
     * 交易金额（元）
     */
    private Float price;

    /**
     * 交易状态，600001未支付/600002支付成功
     */
    private String status;

    /**
     * 课程id（课程发布）
     */
    private Long coursePubId;

    /**
     * 机构id
     */
    private Long companyId;

    /**
     * 机构名称
     */
    private String companyName;

}
