package com.xuecheng.orders.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.orders.model.dto.OrderDetailDto;
import com.xuecheng.orders.model.dto.QueryOrderParamsDto;
import com.xuecheng.orders.model.po.XcOrders;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author itcast
 */
public interface XcOrdersMapper extends BaseMapper<XcOrders> {

    /**
     * 分页查询本机构订单明细（经订单商品关联课程发布表确定机构归属）
     * @param page 分页参数
     * @param companyId 机构id
     * @param query 查询条件
     * @return 订单明细分页数据
     */
    IPage<OrderDetailDto> selectOrgOrders(Page<OrderDetailDto> page, @Param("companyId") Long companyId, @Param("query") QueryOrderParamsDto query);

}
