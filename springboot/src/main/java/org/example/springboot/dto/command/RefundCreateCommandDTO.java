package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建退款命令DTO
 * @author system
 */
@Data
@Schema(description = "创建退款命令DTO")
public class RefundCreateCommandDTO {

    @Schema(description = "订单ID", example = "1")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "退款金额", example = "99.99")
    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额至少为0.01")
    private BigDecimal refundAmount;

    @Schema(description = "退款原因", example = "商品质量问题")
    @NotBlank(message = "退款原因不能为空")
    @Size(min = 5, max = 500, message = "退款原因长度必须在5-500个字符之间")
    private String refundReason;
}
