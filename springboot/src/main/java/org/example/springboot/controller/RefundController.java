package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.RefundAuditCommandDTO;
import org.example.springboot.dto.command.RefundCreateCommandDTO;
import org.example.springboot.dto.response.RefundResponseDTO;
import org.example.springboot.enums.UserType;
import org.example.springboot.service.RefundService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 退款控制器
 * @author system
 */
@Tag(name = "退款管理")
@RestController
@RequestMapping("/shop/refund")
@Slf4j
public class RefundController {

    @Resource
    private RefundService refundService;

    @Operation(summary = "申请退款")
    @PostMapping
    public Result<RefundResponseDTO> createRefund(@Valid @RequestBody RefundCreateCommandDTO dto) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("申请退款，用户ID: {}, 订单ID: {}", userId, dto.getOrderId());
        RefundResponseDTO result = refundService.createRefund(dto, userId);
        return Result.success(result);
    }

    @Operation(summary = "获取退款详情")
    @GetMapping("/{id}")
    public Result<RefundResponseDTO> getRefundDetail(@Parameter(description = "退款ID") @PathVariable Long id) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        String userType = JwtTokenUtils.getCurrentUserType();
        boolean isAdmin = UserType.ADMIN.getCode().equals(userType);
        
        log.info("获取退款详情，退款ID: {}, 用户ID: {}, 角色: {}", id, userId, userType);
        RefundResponseDTO result = refundService.getRefundDetail(id, userId, isAdmin);
        return Result.success(result);
    }

    @Operation(summary = "分页查询用户退款列表")
    @GetMapping("/page")
    public Result<Page<RefundResponseDTO>> getUserRefundPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "退款状态") @RequestParam(required = false) Integer status) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("分页查询用户退款，用户ID: {}, 页码: {}, 大小: {}, 状态: {}", userId, current, size, status);
        Page<RefundResponseDTO> result = refundService.getUserRefundPage(current, size, status, userId);
        return Result.success(result);
    }

    @Operation(summary = "分页查询管理员退款列表")
    @GetMapping("/admin/page")
    public Result<Page<RefundResponseDTO>> getAdminRefundPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "退款状态") @RequestParam(required = false) Integer status) {
        log.info("分页查询管理员退款，页码: {}, 大小: {}, 状态: {}", current, size, status);
        Page<RefundResponseDTO> result = refundService.getAdminRefundPage(current, size, status);
        return Result.success(result);
    }

    @Operation(summary = "审核退款（管理员）")
    @PutMapping("/audit")
    public Result<Void> auditRefund(@Valid @RequestBody RefundAuditCommandDTO dto) {
        Long auditUserId = JwtTokenUtils.getCurrentUserId();
        log.info("审核退款，退款ID: {}, 审核状态: {}, 审核人ID: {}", dto.getRefundId(), dto.getStatus(), auditUserId);
        refundService.auditRefund(dto, auditUserId);
        return Result.success();
    }

    @Operation(summary = "取消退款")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelRefund(@Parameter(description = "退款ID") @PathVariable Long id) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        String userType = JwtTokenUtils.getCurrentUserType();
        boolean isAdmin = UserType.ADMIN.getCode().equals(userType);
        
        log.info("取消退款，退款ID: {}, 用户ID: {}, 是否管理员: {}", id, userId, isAdmin);
        refundService.cancelRefund(id, userId, isAdmin);
        return Result.success();
    }
}
