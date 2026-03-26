package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.OrderRefund;

/**
 * 订单退款Mapper
 * @author system
 */
@Mapper
public interface OrderRefundMapper extends BaseMapper<OrderRefund> {
}
