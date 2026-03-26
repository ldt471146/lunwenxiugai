package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单退款实体类
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_refund")
@Schema(description = "订单退款实体类")
public class OrderRefund {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单ID")
    @NotNull(message = "订单ID不能为空")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "用户ID")
    @NotNull(message = "用户ID不能为空")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "退款金额")
    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.00", message = "退款金额不能小于0")
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    @Schema(description = "退款原因")
    @NotBlank(message = "退款原因不能为空")
    @Size(max = 500, message = "退款原因长度不能超过500个字符")
    @TableField("refund_reason")
    private String refundReason;

    @Schema(description = "退款状态 0待审核 1已批准 2已拒绝 3已退款 4已取消")
    private Integer status;

    @Schema(description = "审核备注")
    @Size(max = 500, message = "审核备注长度不能超过500个字符")
    @TableField("audit_remark")
    private String auditRemark;

    @Schema(description = "审核人ID")
    @TableField("audit_user_id")
    private Long auditUserId;

    @Schema(description = "审核时间")
    @TableField("audit_time")
    private LocalDateTime auditTime;

    @Schema(description = "退款时间")
    @TableField("refund_time")
    private LocalDateTime refundTime;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 是否待审核
     */
    public boolean isPending() {
        return this.status != null && this.status == 0;
    }

    /**
     * 是否已批准
     */
    public boolean isApproved() {
        return this.status != null && this.status == 1;
    }

    /**
     * 是否已拒绝
     */
    public boolean isRejected() {
        return this.status != null && this.status == 2;
    }

    /**
     * 是否已退款
     */
    public boolean isCompleted() {
        return this.status != null && this.status == 3;
    }

    /**
     * 是否已取消
     */
    public boolean isCancelled() {
        return this.status != null && this.status == 4;
    }

    /**
     * 能否审核
     */
    public boolean canAudit() {
        return isPending();
    }

    /**
     * 能否取消
     */
    public boolean canCancel() {
        return isPending() || isApproved();
    }
}
