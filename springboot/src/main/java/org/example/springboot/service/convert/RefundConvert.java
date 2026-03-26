package org.example.springboot.service.convert;

import org.example.springboot.dto.response.RefundResponseDTO;
import org.example.springboot.entity.OrderRefund;
import org.example.springboot.entity.ShopOrder;
import org.example.springboot.enums.RefundStatus;

/**
 * 退款转换类
 * @author system
 */
public class RefundConvert {

    /**
     * Entity转ResponseDTO
     */
    public static RefundResponseDTO toResponseDTO(OrderRefund refund, ShopOrder order) {
        if (refund == null) {
            return null;
        }
        
        RefundResponseDTO dto = new RefundResponseDTO();
        dto.setId(refund.getId());
        dto.setOrderId(refund.getOrderId());
        dto.setUserId(refund.getUserId());
        dto.setRefundAmount(refund.getRefundAmount());
        dto.setRefundReason(refund.getRefundReason());
        dto.setStatus(refund.getStatus());
        dto.setStatusName(RefundStatus.getDescription(refund.getStatus()));
        dto.setAuditRemark(refund.getAuditRemark());
        dto.setAuditUserId(refund.getAuditUserId());
        dto.setAuditTime(refund.getAuditTime());
        dto.setRefundTime(refund.getRefundTime());
        dto.setCreateTime(refund.getCreateTime());
        dto.setUpdateTime(refund.getUpdateTime());
        
        // 添加订单号
        if (order != null) {
            dto.setOrderNo(order.getOrderNo());
        }
        
        return dto;
    }
}
