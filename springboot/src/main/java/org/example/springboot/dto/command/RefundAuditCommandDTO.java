package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 退款审核命令DTO
 * @author system
 */
@Data
@Schema(description = "退款审核命令DTO")
public class RefundAuditCommandDTO {

    @Schema(description = "退款ID", example = "1")
    @NotNull(message = "退款ID不能为空")
    private Long refundId;

    @Schema(description = "审核状态 1已批准 2已拒绝", example = "1")
    @NotNull(message = "审核状态不能为空")
    private Integer status;

    @Schema(description = "审核备注", example = "同意退款")
    @Size(max = 500, message = "审核备注长度不能超过500个字符")
    private String auditRemark;
}
