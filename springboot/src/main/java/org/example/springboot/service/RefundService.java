package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.RefundAuditCommandDTO;
import org.example.springboot.dto.command.RefundCreateCommandDTO;
import org.example.springboot.dto.response.OrderResponseDTO;
import org.example.springboot.dto.response.RefundResponseDTO;
import org.example.springboot.entity.OrderRefund;
import org.example.springboot.entity.ShopOrder;
import org.example.springboot.entity.ShopOrderItem;
import org.example.springboot.entity.ShopProduct;
import org.example.springboot.mapper.ShopOrderItemMapper;
import org.example.springboot.mapper.ShopProductMapper;
import org.example.springboot.enums.OrderStatus;
import org.example.springboot.enums.RefundStatus;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.OrderRefundMapper;
import org.example.springboot.mapper.ShopOrderMapper;
import org.example.springboot.service.convert.RefundConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 退款服务
 * @author system
 */
@Slf4j
@Service
public class RefundService {

    @Resource
    private OrderRefundMapper orderRefundMapper;

    @Resource
    private ShopOrderMapper shopOrderMapper;

    @Resource
    private ShopOrderItemMapper shopOrderItemMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    /**
     * 申请退款
     */
    @Transactional(rollbackFor = Exception.class)
    public RefundResponseDTO createRefund(RefundCreateCommandDTO dto, Long userId) {
        log.info("申请退款，用户ID: {}, 订单ID: {}, 退款金额: {}", userId, dto.getOrderId(), dto.getRefundAmount());
        
        // 1. 验证订单
        ShopOrder order = shopOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 2. 权限校验
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该订单");
        }
        
        // 3. 订单状态校验（只有已支付或已发货的订单才能申请退款）
        if (!order.isPaid() && !order.isShipped()) {
            throw new BusinessException("订单状态不允许申请退款");
        }
        
        // 4. 退款金额校验
        if (dto.getRefundAmount().compareTo(order.getPayAmount()) > 0) {
            throw new BusinessException("退款金额不能超过订单实付金额");
        }
        
        // 5. 检查是否已存在未处理的退款申请
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderRefund::getOrderId, dto.getOrderId());
        wrapper.in(OrderRefund::getStatus, RefundStatus.PENDING.getCode(), RefundStatus.APPROVED.getCode());
        long existingRefund = orderRefundMapper.selectCount(wrapper);
        if (existingRefund > 0) {
            throw new BusinessException("该订单已存在待处理的退款申请");
        }
        
        // 6. 创建退款记录
        OrderRefund refund = OrderRefund.builder()
                .orderId(dto.getOrderId())
                .userId(userId)
                .refundAmount(dto.getRefundAmount())
                .refundReason(dto.getRefundReason())
                .status(RefundStatus.PENDING.getCode())
                .build();
        orderRefundMapper.insert(refund);
        
        log.info("退款申请创建成功，退款ID: {}", refund.getId());
        
        return RefundConvert.toResponseDTO(refund, order);
    }

    /**
     * 获取退款详情
     */
    public RefundResponseDTO getRefundDetail(Long refundId, Long userId, boolean isAdmin) {
        log.info("获取退款详情，退款ID: {}, 用户ID: {}, 是否管理员: {}", refundId, userId, isAdmin);
        
        // 查询退款
        OrderRefund refund = orderRefundMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException("退款记录不存在");
        }
        
        // 权限校验
        if (!isAdmin && !refund.getUserId().equals(userId)) {
            throw new BusinessException("无权查看该退款记录");
        }
        
        // 查询订单
        ShopOrder order = shopOrderMapper.selectById(refund.getOrderId());
        
        return RefundConvert.toResponseDTO(refund, order);
    }

    /**
     * 分页查询用户退款列表
     */
    public Page<RefundResponseDTO> getUserRefundPage(Long current, Long size, Integer status, Long userId) {
        log.info("分页查询用户退款，用户ID: {}, 页码: {}, 大小: {}, 状态: {}", userId, current, size, status);
        
        // 构建分页对象
        Page<OrderRefund> page = new Page<>(current, size);
        
        // 构建查询条件
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderRefund::getUserId, userId);
        if (status != null) {
            wrapper.eq(OrderRefund::getStatus, status);
        }
        wrapper.orderByDesc(OrderRefund::getCreateTime);
        
        // 查询退款
        Page<OrderRefund> refundPage = orderRefundMapper.selectPage(page, wrapper);
        
        // 转换为DTO
        Page<RefundResponseDTO> resultPage = new Page<>(refundPage.getCurrent(), refundPage.getSize(), refundPage.getTotal());
        List<RefundResponseDTO> records = refundPage.getRecords().stream()
                .map(refund -> {
                    ShopOrder order = shopOrderMapper.selectById(refund.getOrderId());
                    return RefundConvert.toResponseDTO(refund, order);
                })
                .collect(Collectors.toList());
        resultPage.setRecords(records);
        
        return resultPage;
    }

    /**
     * 分页查询管理员退款列表
     */
    public Page<RefundResponseDTO> getAdminRefundPage(Long current, Long size, Integer status) {
        log.info("分页查询管理员退款，页码: {}, 大小: {}, 状态: {}", current, size, status);
        
        // 构建分页对象
        Page<OrderRefund> page = new Page<>(current, size);
        
        // 构建查询条件
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OrderRefund::getStatus, status);
        }
        wrapper.orderByDesc(OrderRefund::getCreateTime);
        
        // 查询退款
        Page<OrderRefund> refundPage = orderRefundMapper.selectPage(page, wrapper);
        
        // 转换为DTO
        Page<RefundResponseDTO> resultPage = new Page<>(refundPage.getCurrent(), refundPage.getSize(), refundPage.getTotal());
        List<RefundResponseDTO> records = refundPage.getRecords().stream()
                .map(refund -> {
                    ShopOrder order = shopOrderMapper.selectById(refund.getOrderId());
                    return RefundConvert.toResponseDTO(refund, order);
                })
                .collect(Collectors.toList());
        resultPage.setRecords(records);
        
        return resultPage;
    }

    /**
     * 审核退款（管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(RefundAuditCommandDTO dto, Long auditUserId) {
        log.info("审核退款，退款ID: {}, 审核状态: {}, 审核人ID: {}", dto.getRefundId(), dto.getStatus(), auditUserId);
        
        // 查询退款
        OrderRefund refund = orderRefundMapper.selectById(dto.getRefundId());
        if (refund == null) {
            throw new BusinessException("退款记录不存在");
        }
        
        // 状态校验
        if (!refund.canAudit()) {
            throw new BusinessException("退款状态不允许审核");
        }
        
        // 审核状态校验
        if (dto.getStatus() != RefundStatus.APPROVED.getCode() && dto.getStatus() != RefundStatus.REJECTED.getCode()) {
            throw new BusinessException("审核状态不合法");
        }
        
        // 更新退款记录
        refund.setStatus(dto.getStatus());
        refund.setAuditRemark(dto.getAuditRemark());
        refund.setAuditUserId(auditUserId);
        refund.setAuditTime(LocalDateTime.now());
        
        // 如果批准，则处理退款
        if (dto.getStatus() == RefundStatus.APPROVED.getCode()) {
            refund.setStatus(RefundStatus.COMPLETED.getCode());
            refund.setRefundTime(LocalDateTime.now());
            
            // 恢复库存
            restoreOrderStock(refund.getOrderId());
            
            log.info("退款已批准并完成，库存已恢复，退款ID: {}", refund.getId());
        }
        
        orderRefundMapper.updateById(refund);
        
        log.info("退款审核完成，退款ID: {}", refund.getId());
    }

    /**
     * 取消退款
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelRefund(Long refundId, Long userId, boolean isAdmin) {
        log.info("取消退款，退款ID: {}, 用户ID: {}, 是否管理员: {}", refundId, userId, isAdmin);
        
        // 查询退款
        OrderRefund refund = orderRefundMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException("退款记录不存在");
        }
        
        // 权限校验
        if (!isAdmin && !refund.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该退款记录");
        }
        
        // 状态校验
        if (!refund.canCancel()) {
            throw new BusinessException("退款状态不允许取消");
        }
        
        // 更新退款状态
        refund.setStatus(RefundStatus.CANCELLED.getCode());
        orderRefundMapper.updateById(refund);
        
        log.info("退款取消成功，退款ID: {}", refund.getId());
    }

    /**
     * 填充订单的退款状态（用于详情DTO）
     */
    public void fillRefundStatus(OrderResponseDTO orderDTO, Long orderId) {
        // 查询该订单最新的退款申请
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderRefund::getOrderId, orderId);
        wrapper.orderByDesc(OrderRefund::getCreateTime);
        wrapper.last("LIMIT 1");
        
        OrderRefund refund = orderRefundMapper.selectOne(wrapper);
        
        if (refund != null) {
            orderDTO.setRefundStatus(refund.getStatus());
            orderDTO.setRefundStatusName(RefundStatus.getDescription(refund.getStatus()));
        }
    }

    /**
     * 获取订单ID对应的退款状态
     */
    public java.util.Map<Long, org.example.springboot.dto.response.OrderListResponseDTO> getRefundStatusMap(java.util.List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return new java.util.HashMap<>();
        }
        
        // 查询所有订单的最新退款申请
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(OrderRefund::getOrderId, orderIds);
        List<OrderRefund> refunds = orderRefundMapper.selectList(wrapper);
        
        // 按订单ID分组，取最新的
        java.util.Map<Long, OrderRefund> refundMap = new java.util.HashMap<>();
        for (OrderRefund refund : refunds) {
            OrderRefund existing = refundMap.get(refund.getOrderId());
            if (existing == null || refund.getCreateTime().isAfter(existing.getCreateTime())) {
                refundMap.put(refund.getOrderId(), refund);
            }
        }
        
        return (java.util.Map) refundMap;
    }

    /**
     * 恢复订单库存
     */
    private void restoreOrderStock(Long orderId) {
        // 查询订单明细
        LambdaQueryWrapper<ShopOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrderItem::getOrderId, orderId);
        List<ShopOrderItem> items = shopOrderItemMapper.selectList(wrapper);
        
        // 恢复库存
        for (ShopOrderItem item : items) {
            ShopProduct product = shopProductMapper.selectById(item.getProductId());
            if (product != null) {
                product.addStock(item.getQuantity());
                shopProductMapper.updateById(product);
                log.info("库存已恢复，商品ID: {}, 恢复数量: {}", item.getProductId(), item.getQuantity());
            }
        }
    }
}
