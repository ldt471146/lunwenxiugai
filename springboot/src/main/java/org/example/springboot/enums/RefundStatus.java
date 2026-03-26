package org.example.springboot.enums;

/**
 * 退款状态枚举
 * @author system
 */
public enum RefundStatus {
    
    /**
     * 待审核
     */
    PENDING(0, "待审核"),
    
    /**
     * 已批准
     */
    APPROVED(1, "已批准"),
    
    /**
     * 已拒绝
     */
    REJECTED(2, "已拒绝"),
    
    /**
     * 已退款
     */
    COMPLETED(3, "已退款"),
    
    /**
     * 已取消
     */
    CANCELLED(4, "已取消");

    private final Integer code;
    private final String description;

    RefundStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取枚举
     */
    public static RefundStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RefundStatus status : RefundStatus.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 获取状态描述
     */
    public static String getDescription(Integer code) {
        RefundStatus status = fromCode(code);
        return status != null ? status.description : "未知";
    }
}
